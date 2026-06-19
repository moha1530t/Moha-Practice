package com.moha.practice.models;

import com.moha.practice.enums.PlayerState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerStats {

    private final UUID uuid;
    private String name;
    
    private int sumoElo;
    private int bedfightElo;
    private int fireballElo;
    
    private int wins;
    private int losses;
    private int kills;
    private int deaths;
    
    private int bestStreak;
    private int currentStreak;
    
    private com.moha.practice.enums.KitType lastKit;
    private boolean lastRanked;

    private PlayerState state;
    
    private Map<com.moha.practice.enums.KitType, Map<String, Integer>> customKits;

    public PlayerStats(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.sumoElo = 1000;
        this.bedfightElo = 1000;
        this.fireballElo = 1000;
        this.state = PlayerState.LOBBY;
        this.customKits = new HashMap<>();
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getSumoElo() { return sumoElo; }
    public void setSumoElo(int sumoElo) { this.sumoElo = sumoElo; }

    public int getBedfightElo() { return bedfightElo; }
    public void setBedfightElo(int bedfightElo) { this.bedfightElo = bedfightElo; }

    public int getFireballElo() { return fireballElo; }
    public void setFireballElo(int fireballElo) { this.fireballElo = fireballElo; }

    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public void addWin() { this.wins++; }

    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }
    public void addLoss() { this.losses++; }

    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }
    public void addKill() { this.kills++; }

    public int getDeaths() { return deaths; }
    public void setDeaths(int deaths) { this.deaths = deaths; }
    public void addDeath() { this.deaths++; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public void addStreak() { 
        this.currentStreak++; 
        if(this.currentStreak > this.bestStreak) {
            this.bestStreak = this.currentStreak;
        }
    }
    public void resetStreak() { this.currentStreak = 0; }
    
    public com.moha.practice.enums.KitType getLastKit() { return lastKit; }
    public void setLastKit(com.moha.practice.enums.KitType lastKit) { this.lastKit = lastKit; }
    
    public boolean isLastRanked() { return lastRanked; }
    public void setLastRanked(boolean lastRanked) { this.lastRanked = lastRanked; }

    public PlayerState getState() { return state; }
    public void setState(PlayerState state) { this.state = state; }

    public Map<com.moha.practice.enums.KitType, Map<String, Integer>> getCustomKits() { return customKits; }
    public void setCustomKits(Map<com.moha.practice.enums.KitType, Map<String, Integer>> customKits) { this.customKits = customKits; }
}
