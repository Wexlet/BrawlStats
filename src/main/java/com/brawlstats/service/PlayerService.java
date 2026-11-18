package com.brawlstats.service;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.Player;
import com.brawlstats.repository.BattleRepository;
import com.brawlstats.repository.PlayerRepository;

import com.brawlstats.util.IpLimiter;
import com.fasterxml.jackson.databind.JsonNode;


import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PlayerService {
    private static final Logger LOG = Logger.getLogger(PlayerService.class.getName());
    private static final PlayerService playerService = new PlayerService();
    public static PlayerService get() { return playerService; }

    private final PlayerRepository players = new PlayerRepository();
    private final BattleRepository battles = new BattleRepository();
    private final BrawlApiService api = BrawlApiService.get();
    private final IpLimiter newPlayerLimiter = new IpLimiter(10, 60_000);
    private final Object[] locks = new Object[64];

    private PlayerService() {
        for (int i = 0; i < locks.length; i++) locks[i] = new Object();
    }

    /** Из БД; если там нет — из Brawl API (с сохранением профиля и боёв). */
    public Player getOrFetch(String tag, String clientIp) {
        Optional<Player> found = players.findByTag(tag);
        if (found.isPresent()) return found.get();

        if (!newPlayerLimiter.tryAcquire(clientIp)) {
            throw new AppException(429, "TOO_MANY_REQUESTS",
                    "Слишком много поисков новых игроков. Подождите минуту.");
        }

        synchronized (locks[Math.floorMod(tag.hashCode(), locks.length)]) {
            found = players.findByTag(tag);
            if (found.isPresent()) return found.get();

            Player fresh = fromJson(tag, api.fetchPlayer(tag));
            players.insertPlayer(fresh);
            try {
                importBattles(tag);
            } catch (AppException e) {
                LOG.log(Level.WARNING, "Не удалось получить журнал боёв для #" + tag + ": " + e.getMessage());
            }
            return players.findByTag(tag).orElse(fresh);
        }
    }

    public Player openPlayer(String tag, String clientIp) {
        Player p = getOrFetch(tag, clientIp);
        players.updateLastVisit(tag);
        return p;
    }

    public Player refresh(String tag) {
        Player fresh = fromJson(tag, api.fetchPlayer(tag));
        players.insertPlayer(fresh);
        importBattles(tag);
        return players.findByTag(tag).orElse(fresh);
    }

    private void importBattles(String tag) {
        JsonNode items = api.fetchBattleLog(tag);
        battles.saveAll(tag, BattleParser.parse(tag, items));
        players.markBattleCheck(tag);
    }

    private static Player fromJson(String tag, JsonNode n) {
        JsonNode club = n.path("club");
        return new Player(
                tag,
                n.path("name").asText(tag),
                n.path("trophies").asInt(),
                n.path("highestTrophies").asInt(),
                n.path("expLevel").asInt(),
                n.path("icon").path("id").asInt(),
                club.has("name") ? club.get("name").asText() : null,
                null, null, null
        );
    }
}