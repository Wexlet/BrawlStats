package com.brawlstats.model;

import java.time.LocalDateTime;

public class Player {
    private String tag;
    private String name;
    private int trophies;
    private int highestTrophies;
    private int expLevel;
    private int iconId;
    private String clubName;
    private LocalDateTime updatedAt;
    private LocalDateTime lastBattleCheck;
    private LocalDateTime lastVisit;

    private String note;

    public Player() {
    }

    public Player(String tag, String name, int trophies, int highestTrophies, int expLevel,
                  int iconId, String clubName, LocalDateTime updatedAt, LocalDateTime lastBattleCheck,
                  LocalDateTime lastVisit) {
        this.tag = tag;
        this.name = name;
        this.trophies = trophies;
        this.highestTrophies = highestTrophies;
        this.expLevel = expLevel;
        this.iconId = iconId;
        this.clubName = clubName;
        this.updatedAt = updatedAt;
        this.lastBattleCheck = lastBattleCheck;
        this.lastVisit = lastVisit;
    }

    public String getTag() { return tag; }
    public String getName() { return name; }
    public int getTrophies() { return trophies; }
    public int getHighestTrophies() { return highestTrophies; }
    public int getExpLevel() { return expLevel; }
    public int getIconId() { return iconId; }
    public String getClubName() { return clubName; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getLastBattleCheck() { return lastBattleCheck; }
    public LocalDateTime getLastVisit() { return lastVisit; }
    public String getNote() { return note; }

    public void setNote(String note) { this.note = note; }
    public void setTag(String tag) { this.tag = tag; }
    public void setName(String name) { this.name = name; }
    public void setTrophies(int trophies) { this.trophies = trophies; }
    public void setHighestTrophies(int highestTrophies) { this.highestTrophies = highestTrophies; }
    public void setExpLevel(int expLevel) { this.expLevel = expLevel; }
    public void setIconId(int iconId) { this.iconId = iconId; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setLastBattleCheck(LocalDateTime lastBattleCheck) { this.lastBattleCheck = lastBattleCheck; }
    public void setLastVisit(LocalDateTime lastVisit) { this.lastVisit = lastVisit; }
}