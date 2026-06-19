package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.MatchInfo;
import com.moha.practice.models.PlayerStats;
import fr.mrmicky.fastboard.FastBoard;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManager {

    private final PracticePlugin plugin;
    private final Map<UUID, FastBoard> boards;

    public ScoreboardManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.boards = new ConcurrentHashMap<>();
        
        Bukkit.getScheduler().runTaskTimer(plugin, this::updateBoards, 0L, 20L); // Update every second
    }

    public void setupBoard(Player player) {
        FastBoard board = new FastBoard(player);
        String title = plugin.getScoreboardsConfig().getString("title", "&b&lBlyx Practice");
        board.updateTitle(ChatColor.translateAlternateColorCodes('&', title));
        boards.put(player.getUniqueId(), board);
    }

    public void removeBoard(Player player) {
        FastBoard board = boards.remove(player.getUniqueId());
        if (board != null) {
            board.delete();
        }
    }

    private void updateBoards() {
        for (FastBoard board : boards.values()) {
            updateBoard(board);
        }
    }

    private void updateBoard(FastBoard board) {
        Player player = board.getPlayer();
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());

        if (stats == null) return;

        List<String> rawLines = new ArrayList<>();
        org.bukkit.configuration.file.FileConfiguration config = plugin.getScoreboardsConfig();

        if (stats.getState() == PlayerState.LOBBY) {
            rawLines = config.getStringList("LOBBY");
        } else if (stats.getState() == PlayerState.QUEUED) {
            rawLines = config.getStringList("QUEUED");
        } else if (stats.getState() == PlayerState.SPECTATING) {
            rawLines = config.getStringList("SPECTATING");
        } else if (stats.getState() == PlayerState.FIGHTING) {
            MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
            if (match != null) {
                String kitName = match.getKit().name();
                rawLines = config.getStringList("FIGHTING." + kitName);
                if (rawLines == null || rawLines.isEmpty()) {
                    rawLines = config.getStringList("FIGHTING.DEFAULT");
                }
            }
        }

        if (rawLines == null || rawLines.isEmpty()) {
            return;
        }

        List<String> lines = new ArrayList<>();
        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        
        String wins = String.valueOf(stats.getWins());
        String streak = String.valueOf(stats.getCurrentStreak());
        String online = String.valueOf(Bukkit.getOnlinePlayers().size());
        
        String opponentName = "Disconnected";
        String opponentPing = "?";
        String ping = String.valueOf(getPing(player));
        String kills = "0";
        String redStatus = ChatColor.GREEN + "✓";
        String blueStatus = ChatColor.GREEN + "✓";

        if (match != null) {
            Player opponent = Bukkit.getPlayer(match.getOpponent(player.getUniqueId()));
            if (opponent != null) {
                opponentName = opponent.getName();
                opponentPing = String.valueOf(getPing(opponent));
            }
            
            boolean isP1 = player.getUniqueId().equals(match.getPlayer1());
            kills = String.valueOf(isP1 ? match.getP1Kills() : match.getP2Kills());
            redStatus = match.isP1BedBroken() ? ChatColor.RED + "✗" : ChatColor.GREEN + "✓";
            blueStatus = match.isP2BedBroken() ? ChatColor.RED + "✗" : ChatColor.GREEN + "✓";
        }

        for (String line : rawLines) {
            line = line.replace("%wins%", wins)
                       .replace("%streak%", streak)
                       .replace("%online%", online)
                       .replace("%opponent%", opponentName)
                       .replace("%ping%", ping)
                       .replace("%opponent_ping%", opponentPing)
                       .replace("%kills%", kills)
                       .replace("%red_status%", redStatus)
                       .replace("%blue_status%", blueStatus);
            
            lines.add(ChatColor.translateAlternateColorCodes('&', line));
        }

        board.updateLines(lines);
    }
    
    private int getPing(Player player) {
        try {
            Object entityPlayer = player.getClass().getMethod("getHandle").invoke(player);
            return (int) entityPlayer.getClass().getField("ping").get(entityPlayer);
        } catch (Exception e) {
            return 0;
        }
    }
}
