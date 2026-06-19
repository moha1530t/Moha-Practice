package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class QueueCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public QueueCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (command.getName().equalsIgnoreCase("leavequeue") || (args.length > 0 && args[0].equalsIgnoreCase("leave"))) {
            if (plugin.getQueueManager().isQueued(player.getUniqueId())) {
                plugin.getQueueManager().removeFromQueue(player);
            } else {
                player.sendMessage(ChatColor.RED + "You are not in a queue.");
            }
            return true;
        }

        if (command.getName().equalsIgnoreCase("queues")) {
            player.sendMessage(ChatColor.AQUA + "--- Active Queues ---");
            for (KitType kit : KitType.values()) {
                int unranked = plugin.getQueueManager().getQueueCount(kit, false);
                int ranked = plugin.getQueueManager().getQueueCount(kit, true);
                player.sendMessage(ChatColor.GRAY + kit.getDisplayName() + ": " + ChatColor.WHITE + unranked + " Unranked / " + ranked + " Ranked");
            }
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /queue <kit> [ranked|unranked]");
            return true;
        }

        KitType kit;
        try {
            kit = KitType.valueOf(args[0].toUpperCase());
        } catch (IllegalArgumentException e) {
            player.sendMessage(ChatColor.RED + "Invalid kit type. Try SUMO, BEDFIGHT, or FIREBALL_FIGHT.");
            return true;
        }

        boolean ranked = false;
        if (args.length > 1 && args[1].equalsIgnoreCase("ranked")) {
            ranked = true;
        }

        if (plugin.getQueueManager().isQueued(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You are already in a queue. Use /leavequeue first.");
            return true;
        }

        plugin.getQueueManager().addToQueue(player, kit, ranked);
        return true;
    }
}
