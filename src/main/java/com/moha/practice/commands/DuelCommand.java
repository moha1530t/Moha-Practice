package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DuelCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public DuelCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (command.getName().equalsIgnoreCase("accept")) {
            if (args.length != 1) {
                player.sendMessage(ChatColor.RED + "Usage: /accept <player>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(ChatColor.RED + "Player not found or offline.");
                return true;
            }
            
            plugin.getDuelManager().acceptDuel(player, target);
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Usage: /duel <player> [kit]");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || target.equals(player)) {
            player.sendMessage(ChatColor.RED + "Invalid player.");
            return true;
        }

        KitType kit = KitType.SUMO; // Default
        if (args.length > 1) {
            try {
                kit = KitType.valueOf(args[1].toUpperCase());
            } catch (IllegalArgumentException e) {
                player.sendMessage(ChatColor.RED + "Invalid kit type.");
                return true;
            }
        }

        plugin.getDuelManager().sendDuelRequest(player, target, kit);
        return true;
    }
}
