package com.brawlstats.model;

import java.time.LocalDateTime;

public class PlayerBattle {
    private LocalDateTime battleTime;
    private String type;
    private String mode;
    private String map;
    private String result;
    private Integer place;
    private Integer trophyChange;
    private Integer duration;
    private Integer brawlerId;
    private String brawlerName;
    private boolean starPlayer;

    public PlayerBattle() {
    }

    public PlayerBattle(LocalDateTime battleTime, String type, String mode, String map, String result,
                        Integer place, Integer trophyChange, Integer duration, Integer brawlerId,
                        String brawlerName, boolean starPlayer) {
        this.battleTime = battleTime;
        this.type = type;
        this.mode = mode;
        this.map = map;
        this.result = result;
        this.place = place;
        this.trophyChange = trophyChange;
        this.duration = duration;
        this.brawlerId = brawlerId;
        this.brawlerName = brawlerName;
        this.starPlayer = starPlayer;
    }

    public LocalDateTime getBattleTime() { return battleTime; }
    public String getType() { return type; }
    public String getMode() { return mode; }
    public String getMap() { return map; }
    public String getResult() { return result; }
    public Integer getPlace() { return place; }
    public Integer getTrophyChange() { return trophyChange; }
    public Integer getDuration() { return duration; }
    public Integer getBrawlerId() { return brawlerId; }
    public String getBrawlerName() { return brawlerName; }
    public boolean isStarPlayer() { return starPlayer; }

    public void setBattleTime(LocalDateTime battleTime) { this.battleTime = battleTime; }
    public void setType(String type) { this.type = type; }
    public void setMode(String mode) { this.mode = mode; }
    public void setMap(String map) { this.map = map; }
    public void setResult(String result) { this.result = result; }
    public void setPlace(Integer place) { this.place = place; }
    public void setTrophyChange(Integer trophyChange) { this.trophyChange = trophyChange; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public void setBrawlerId(Integer brawlerId) { this.brawlerId = brawlerId; }
    public void setBrawlerName(String brawlerName) { this.brawlerName = brawlerName; }
    public void setStarPlayer(boolean starPlayer) { this.starPlayer = starPlayer; }
}
