package com.moha.practice.commands;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.models.ArenaTemplate;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ArenaCommand implements CommandExecutor {

    private final PracticePlugin plugin;

    public ArenaCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        
        if (!player.hasPermission("mohapractice.admin")) {
            player.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("create") && args.length == 3) {
            String name = args[1];
            KitType type;
            try {
                type = KitType.valueOf(args[2].toUpperCase());
            } catch (IllegalArgumentException e) {
                player.sendMessage(ChatColor.RED + "Invalid kit type.");
                return true;
            }

            ArenaTemplate template = plugin.getArenaManager().createArenaWorld(name, type);
            if (template == null) {
                player.sendMessage(ChatColor.RED + "Template already exists.");
            } else {
                player.sendMessage(ChatColor.GREEN + "Created void world for arena " + name);
                player.teleport(new org.bukkit.Location(org.bukkit.Bukkit.getWorld("world_" + name), 0.5, 101.0, 0.5));
            }
            return true;
        }

        if (sub.equals("delete") && args.length == 2) {
            plugin.getArenaManager().deleteTemplate(args[1]);
            player.sendMessage(ChatColor.GREEN + "Arena template " + args[1] + " deleted.");
            return true;
        }

        if (sub.equals("list")) {
            player.sendMessage(ChatColor.AQUA + "Arenas Templates:");
            for (ArenaTemplate template : plugin.getArenaManager().getTemplates()) {
                player.sendMessage(ChatColor.GRAY + "- " + template.getName() + " (" + template.getType().name() + ") - Setup: " + template.isSetup());
            }
            return true;
        }

        if (sub.equals("tp") && args.length == 2) {
            ArenaTemplate target = plugin.getArenaManager().getTemplate(args[1]);
            if (target != null) {
                if (target.getSpawn1() != null) player.teleport(target.getSpawn1());
                else player.teleport(new org.bukkit.Location(org.bukkit.Bukkit.getWorld("world_" + target.getName()), 0.5, 101.0, 0.5));
                player.sendMessage(ChatColor.GREEN + "Teleported to template " + target.getName());
            } else {
                player.sendMessage(ChatColor.RED + "Template not found.");
            }
            return true;
        }

        ArenaTemplate template = plugin.getArenaManager().getTemplateAt(player.getLocation());

        if (sub.equals("pos1") || sub.equals("pos2")) {
            ArenaTemplate target = template;
            if (target == null && args.length == 2) {
                target = plugin.getArenaManager().getTemplate(args[1]);
            } else if (target == null) {
                String worldName = player.getWorld().getName();
                if (worldName.startsWith("world_")) {
                    target = plugin.getArenaManager().getTemplate(worldName.substring(6));
                }
            }
            
            if (target == null) {
                player.sendMessage(ChatColor.RED + "You are not in a template world. Use /arena " + sub + " <name>");
                return true;
            }

            if (sub.equals("pos1")) target.setPos1(player.getLocation());
            else target.setPos2(player.getLocation());
            
            plugin.getArenaManager().saveTemplate(target);
            player.sendMessage(ChatColor.GREEN + "Set " + sub + " for template " + target.getName());
            return true;
        }

        if (template == null) {
            String worldName = player.getWorld().getName();
            if (worldName.startsWith("world_")) {
                template = plugin.getArenaManager().getTemplate(worldName.substring(6));
            }
        }

        if (template == null) {
            player.sendMessage(ChatColor.RED + "You are not standing in an arena template world/region.");
            return true;
        }

        switch (sub) {
            case "info":
                player.sendMessage(ChatColor.AQUA + "Template: " + ChatColor.WHITE + template.getName());
                player.sendMessage(ChatColor.AQUA + "Type: " + ChatColor.WHITE + template.getType().name());
                player.sendMessage(ChatColor.AQUA + "Setup: " + ChatColor.WHITE + template.isSetup());
                break;
            case "enable":
                template.setEnabled(true);
                plugin.getArenaManager().saveTemplate(template);
                player.sendMessage(ChatColor.GREEN + "Enabled template.");
                break;
            case "disable":
                template.setEnabled(false);
                plugin.getArenaManager().saveTemplate(template);
                player.sendMessage(ChatColor.GREEN + "Disabled template.");
                break;
            case "setspawn1":
                template.setSpawn1(player.getLocation());
                plugin.getArenaManager().saveTemplate(template);
                player.sendMessage(ChatColor.GREEN + "Set spawn1");
                break;
            case "setspawn2":
                template.setSpawn2(player.getLocation());
                plugin.getArenaManager().saveTemplate(template);
                player.sendMessage(ChatColor.GREEN + "Set spawn2");
                break;
            case "setbed1":
                org.bukkit.block.Block b1 = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 5);
                if (b1 != null && b1.getType() == org.bukkit.Material.BED_BLOCK) {
                    template.setBed1(b1.getLocation());
                    plugin.getArenaManager().saveTemplate(template);
                    player.sendMessage(ChatColor.GREEN + "Set bed1 to the bed you are looking at.");
                } else {
                    player.sendMessage(ChatColor.RED + "You must be looking at a bed block!");
                }
                break;
            case "setbed2":
                org.bukkit.block.Block b2 = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 5);
                if (b2 != null && b2.getType() == org.bukkit.Material.BED_BLOCK) {
                    template.setBed2(b2.getLocation());
                    plugin.getArenaManager().saveTemplate(template);
                    player.sendMessage(ChatColor.GREEN + "Set bed2 to the bed you are looking at.");
                } else {
                    player.sendMessage(ChatColor.RED + "You must be looking at a bed block!");
                }
                break;
            case "save":
                plugin.getArenaManager().compileAndInstantiate(template);
                player.sendMessage(ChatColor.GREEN + "Template schematic saved and instances compiled.");
                break;
            default:
                sendHelp(player);
                break;
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.AQUA + "--- Arena Commands ---");
        player.sendMessage(ChatColor.GRAY + "/arena create <name> <type>");
        player.sendMessage(ChatColor.GRAY + "/arena delete <name>");
        player.sendMessage(ChatColor.GRAY + "/arena list");
        player.sendMessage(ChatColor.GRAY + "/arena tp <name>");
        player.sendMessage(ChatColor.GRAY + "/arena pos1/pos2 [name]");
        player.sendMessage(ChatColor.GRAY + "/arena setspawn1/setspawn2");
        player.sendMessage(ChatColor.GRAY + "/arena setbed1/setbed2");
        player.sendMessage(ChatColor.GRAY + "/arena enable/disable");
        player.sendMessage(ChatColor.GRAY + "/arena save");
    }
}
