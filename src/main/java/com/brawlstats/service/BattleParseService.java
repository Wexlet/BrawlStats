package com.brawlstats.service;

import com.brawlstats.model.PlayerBattle;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class BattleParseService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss.SSSX");

    private BattleParseService() {}

    public static List<PlayerBattle> parse(String tag, JsonNode items) {
        List<PlayerBattle> out = new ArrayList<>();
        if (items == null || !items.isArray()) return out;
        for (JsonNode item : items) {
            try {
                PlayerBattle r = parseOne(tag, item);
                if (r != null) out.add(r);
            } catch (RuntimeException e) {
            }
        }
        return out;
    }

    private static PlayerBattle parseOne(String tag, JsonNode item) {
        String timeText = text(item, "battleTime");
        if (timeText == null) return null;
        LocalDateTime time = OffsetDateTime.parse(timeText, TIME)
                .atZoneSameInstant(ZoneId.of("Europe/Moscow"))
                .toLocalDateTime();

        JsonNode battle = item.path("battle");
        JsonNode event = item.path("event");

        String mode = text(battle, "mode");
        if (mode == null) mode = text(event, "mode");
        if (mode == null) mode = "unknown";
        String type = text(battle, "type");
        if (type == null) type = "unknown";

        JsonNode me = findMe(battle, tag);
        Integer brawlerId = null;
        String brawlerName = null;
        if (me != null) {
            JsonNode br = me.path("brawler");
            if (br.isMissingNode() && me.path("brawlers").isArray() && !me.path("brawlers").isEmpty()) {
                br = me.path("brawlers").get(0);
            }
            brawlerId = intOrNull(br, "id");
            brawlerName = text(br, "name");
        }

        boolean star = normalize(battle.path("starPlayer").path("tag").asText("")).equals(tag);

        return new PlayerBattle(time, type, mode, text(event, "map"), text(battle, "result"),
                intOrNull(battle, "rank"), intOrNull(battle, "trophyChange"), intOrNull(battle, "duration"),
                brawlerId, brawlerName, star);
    }

    private static JsonNode findMe(JsonNode battle, String tag) {
        JsonNode teams = battle.path("teams");
        if (teams.isArray()) {
            for (JsonNode team : teams) {
                for (JsonNode p : team) {
                    if (normalize(p.path("tag").asText("")).equals(tag)) return p;
                }
            }
        }
        JsonNode players = battle.path("players");
        if (players.isArray()) {
            for (JsonNode p : players) {
                if (normalize(p.path("tag").asText("")).equals(tag)) return p;
            }
        }
        return null;
    }

    private static String normalize(String tag) {
        return tag.replace("#", "").toUpperCase();
    }

    private static String text(JsonNode n, String field) {
        JsonNode v = n.get(field);
        return (v == null || v.isNull()) ? null : v.asText();
    }

    private static Integer intOrNull(JsonNode n, String field) {
        JsonNode v = n.get(field);
        return (v != null && v.isNumber()) ? v.asInt() : null;
    }
}