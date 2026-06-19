package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.models.PlayerStats;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StatsCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public StatsCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats == null) {
            player.sendMessage(ChatColor.RED + "Stats not loaded.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("elo")) {
            player.sendMessage(ChatColor.AQUA + "--- Your Elo ---");
            player.sendMessage(ChatColor.GRAY + "Sumo: " + ChatColor.WHITE + stats.getSumoElo());
            player.sendMessage(ChatColor.GRAY + "BedFight: " + ChatColor.WHITE + stats.getBedfightElo());
            player.sendMessage(ChatColor.GRAY + "Fireball Fight: " + ChatColor.WHITE + stats.getFireballElo());
            return true;
        }

        player.sendMessage(ChatColor.AQUA + "--- Your Stats ---");
        player.sendMessage(ChatColor.GRAY + "Wins: " + ChatColor.GREEN + stats.getWins());
        player.sendMessage(ChatColor.GRAY + "Losses: " + ChatColor.RED + stats.getLosses());
        player.sendMessage(ChatColor.GRAY + "Kills: " + ChatColor.GREEN + stats.getKills());
        player.sendMessage(ChatColor.GRAY + "Deaths: " + ChatColor.RED + stats.getDeaths());
        player.sendMessage(ChatColor.GRAY + "Current Streak: " + ChatColor.WHITE + stats.getCurrentStreak());
        player.sendMessage(ChatColor.GRAY + "Best Streak: " + ChatColor.WHITE + stats.getBestStreak());
        return true;
    }
}
