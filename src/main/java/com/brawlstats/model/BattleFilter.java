package com.brawlstats.model;

import java.time.LocalDateTime;
import java.util.List;


public class BattleFilter {
    private final List<String> battleTypes;
    private final List<String> gameModes;
    private final List<String> brawlerNames;
    private final LocalDateTime startDate;
    private final int maxResults;

    public BattleFilter(List<String> battleTypes, List<String> gameModes, List<String> brawlerNames, LocalDateTime startDate, int maxResults) {
        this.battleTypes = battleTypes;
        this.gameModes = gameModes;
        this.brawlerNames = brawlerNames;
        this.startDate = startDate;
        this.maxResults = maxResults;
    }

    public List<String> getBattleTypes() { return battleTypes; }
    public List<String> getGameModes() { return gameModes; }
    public List<String> getBrawlerNames() { return brawlerNames; }
    public LocalDateTime getStartDate() { return startDate; }
    public int getMaxResults() { return maxResults; }
}