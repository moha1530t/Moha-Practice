package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.models.MatchInfo;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.PlayerStats;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LeaveCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public LeaveCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Players only.");
            return true;
        }

        Player player = (Player) sender;
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        
        if (stats == null) return true;

        if (stats.getState() == PlayerState.QUEUED) {
            plugin.getQueueManager().removeFromQueue(player);
            com.moha.practice.listeners.PlayerConnectionListener.giveLobbyItems(player);
            player.sendMessage(ChatColor.YELLOW + "You have left the queue.");
        } else if (stats.getState() == PlayerState.FIGHTING) {
            MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
            if (match != null) {
                plugin.getMatchManager().endMatch(match, match.getOpponent(player.getUniqueId()), false);
                player.sendMessage(ChatColor.RED + "You forfeited the match.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "You are not in a match or queue.");
        }

        return true;
    }
}
