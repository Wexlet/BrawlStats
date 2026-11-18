package com.brawlstats.service;

import com.brawlstats.model.PlayerBattle;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;


public final class WinrateService {
    private WinrateService() {}

    public static Map<String, Object> compute(List<PlayerBattle> battles, int soloRank, int duoRank) {
        int wins = 0, losses = 0, draws = 0;
        boolean hasShowdown = false;
        Map<String, int[]> byMode = new LinkedHashMap<>();
        Map<String, int[]> byBrawler = new LinkedHashMap<>();
        Map<Integer, Integer> placesSolo = new TreeMap<>();
        Map<Integer, Integer> placesDuo = new TreeMap<>();

        for (PlayerBattle b : battles) {
            int outcome; // 1 победа, 0 поражение, 2 ничья, -1 не учитываем
            if (b.getPlace() != null) {
                hasShowdown = true;
                boolean duo = b.getMode().toLowerCase(Locale.ROOT).startsWith("duo");
                (duo ? placesDuo : placesSolo).merge(b.getPlace(), 1, Integer::sum);
                outcome = b.getPlace() <= (duo ? duoRank : soloRank) ? 1 : 0;
            } else if ("victory".equals(b.getResult())) {
                outcome = 1;
            } else if ("defeat".equals(b.getResult())) {
                outcome = 0;
            } else if ("draw".equals(b.getResult())) {
                outcome = 2;
            } else {
                continue;
            }

            if (outcome == 1) wins++;
            else if (outcome == 0) losses++;
            else draws++;

            tally(byMode, b.getMode(), outcome);
            if (b.getBrawlerName() != null) tally(byBrawler, b.getBrawlerName(), outcome);
        }

        int total = wins + losses + draws;
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("total", total);
        res.put("wins", wins);
        res.put("losses", losses);
        res.put("draws", draws);
        res.put("winrate", pct(wins, total));
        res.put("hasShowdown", hasShowdown);
        res.put("byMode", rows(byMode, 20));
        res.put("byBrawler", rows(byBrawler, 15));
        res.put("placesSolo", placesSolo);
        res.put("placesDuo", placesDuo);
        return res;
    }

    private static void tally(Map<String, int[]> map, String key, int outcome) {
        int[] a = map.computeIfAbsent(key, k -> new int[2]); // [игр, побед]
        a[0]++;
        if (outcome == 1) a[1]++;
    }

    private static List<Map<String, Object>> rows(Map<String, int[]> map, int limit) {
        return map.entrySet().stream()
                .sorted((x, y) -> Integer.compare(y.getValue()[0], x.getValue()[0]))
                .limit(limit)
                .map(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", e.getKey());
                    row.put("games", e.getValue()[0]);
                    row.put("wins", e.getValue()[1]);
                    row.put("winrate", pct(e.getValue()[1], e.getValue()[0]));
                    return row;
                })
                .toList();
    }

    private static double pct(int wins, int total) {
        return total == 0 ? 0 : Math.round(wins * 1000.0 / total) / 10.0;
    }
}
