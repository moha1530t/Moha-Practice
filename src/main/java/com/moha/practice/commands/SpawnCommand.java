package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.PlayerState;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public SpawnCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        
        com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        
        if (stats != null && stats.getState() != PlayerState.LOBBY) {
            player.sendMessage(ChatColor.RED + "You cannot teleport to spawn right now.");
            return true;
        }

        org.bukkit.Location spawn = plugin.getSpawnLocation();
        player.teleport(spawn);
        player.sendMessage(ChatColor.GREEN + "Teleported to spawn.");
        return true;
    }
}
