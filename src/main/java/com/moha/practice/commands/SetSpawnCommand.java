package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetSpawnCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public SetSpawnCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        
        if (!player.hasPermission("practice.admin")) {
            player.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }

        Location loc = player.getLocation();
        
        plugin.getConfig().set("spawn.world", loc.getWorld().getName());
        plugin.getConfig().set("spawn.x", loc.getX());
        plugin.getConfig().set("spawn.y", loc.getY());
        plugin.getConfig().set("spawn.z", loc.getZ());
        plugin.getConfig().set("spawn.yaw", loc.getYaw());
        plugin.getConfig().set("spawn.pitch", loc.getPitch());
        
        plugin.saveConfig();
        
        player.sendMessage(ChatColor.GREEN + "Spawn location has been set successfully!");
        return true;
    }
}
