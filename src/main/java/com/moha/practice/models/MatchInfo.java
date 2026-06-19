package com.moha.practice.models;

import com.moha.practice.enums.KitType;
import com.moha.practice.enums.MatchState;
import org.bukkit.block.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MatchInfo {

    private final UUID player1;
    private final UUID player2;
    private final ArenaInstance arena;
    private final KitType kit;
    private final boolean ranked;
    
    private MatchState state;
    private long startTime;
    private int duration;
    
    // For resetting blocks in BedFight / Fireball
    private final List<BlockState> placedBlocks;
    private final List<BlockState> brokenBlocks;
    
    private boolean p1BedBroken;
    private boolean p2BedBroken;
    
    private int p1Kills;
    private int p2Kills;

    public MatchInfo(UUID player1, UUID player2, ArenaInstance arena, KitType kit, boolean ranked) {
        this.player1 = player1;
        this.player2 = player2;
        this.arena = arena;
        this.kit = kit;
        this.ranked = ranked;
        this.state = MatchState.WAITING;
        
        this.placedBlocks = new ArrayList<>();
        this.brokenBlocks = new ArrayList<>();
    }

    public UUID getPlayer1() { return player1; }
    public UUID getPlayer2() { return player2; }
    
    public boolean isParticipant(UUID uuid) {
        return player1.equals(uuid) || player2.equals(uuid);
    }
    
    public UUID getOpponent(UUID uuid) {
        if(player1.equals(uuid)) return player2;
        if(player2.equals(uuid)) return player1;
        return null;
    }

    public ArenaInstance getArena() { return arena; }
    public KitType getKit() { return kit; }
    public boolean isRanked() { return ranked; }

    public MatchState getState() { return state; }
    public void setState(MatchState state) { this.state = state; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public List<BlockState> getPlacedBlocks() { return placedBlocks; }
    public void addPlacedBlock(BlockState state) { this.placedBlocks.add(state); }

    public List<BlockState> getBrokenBlocks() { return brokenBlocks; }
    public void addBrokenBlock(BlockState state) { this.brokenBlocks.add(state); }
    
    public boolean isP1BedBroken() { return p1BedBroken; }
    public void setP1BedBroken(boolean p1BedBroken) { this.p1BedBroken = p1BedBroken; }

    public boolean isP2BedBroken() { return p2BedBroken; }
    public void setP2BedBroken(boolean p2BedBroken) { this.p2BedBroken = p2BedBroken; }
    
    public int getP1Kills() { return p1Kills; }
    public void addP1Kill() { this.p1Kills++; }
    
    public int getP2Kills() { return p2Kills; }
    public void addP2Kill() { this.p2Kills++; }
}
