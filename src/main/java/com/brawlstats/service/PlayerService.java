package com.brawlstats.service;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.Player;
import com.brawlstats.repository.BattleRepository;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.util.IpLimiter;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

public class PlayerService {
    private static final Logger LOG = LogManager.getLogger(PlayerService.class);

    private final PlayerRepository players;
    private final BattleRepository battles;
    private final BrawlApiService api;
    private final IpLimiter newPlayerLimiter = new IpLimiter(10, 60_000);
    private final Object[] locks = new Object[64];

    public PlayerService(PlayerRepository players, BattleRepository battles, BrawlApiService api) {
        this.players = players;
        this.battles = battles;
        this.api = api;
        for (int i = 0; i < locks.length; i++) locks[i] = new Object();
    }

    public Player getOrFetch(String tag, String clientIp) {
        Optional<Player> found = players.findByTag(tag);
        if (found.isPresent()) return found.get();

        if (!newPlayerLimiter.tryAcquire(clientIp)) {
            throw new AppException(429, "TOO_MANY_REQUESTS",
                    "Слишком много поисков новых игроков");
        }

        synchronized (locks[Math.floorMod(tag.hashCode(), locks.length)]) {
            found = players.findByTag(tag);
            if (found.isPresent()) return found.get();

            Player fresh = fromJson(tag, api.fetchPlayer(tag));
            players.insertPlayer(fresh);
            try {
                importBattles(tag);
            } catch (AppException e) {
                LOG.warn("Не удалось получить историю боёв для #{}: {}", tag, e.getMessage());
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
        battles.saveAll(tag, BattleParseService.parse(tag, items));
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