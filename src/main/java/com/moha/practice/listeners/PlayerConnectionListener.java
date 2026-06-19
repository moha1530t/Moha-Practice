package com.moha.practice.listeners;

import com.moha.practice.PracticePlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final PracticePlugin plugin;

    public PlayerConnectionListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);
        Player player = event.getPlayer();
        
        plugin.getPlayerManager().loadProfile(player);
        plugin.getScoreboardManager().setupBoard(player);
        
        // Reset player state
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        
        // Teleport to spawn
        org.bukkit.Location spawn = plugin.getSpawnLocation();
        player.teleport(spawn);
        
        giveLobbyItems(player);

        // Unhide
        for (Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
            player.showPlayer(p);
            p.showPlayer(player);
        }
    }

    public static void giveLobbyItems(Player player) {
        player.getInventory().clear();
        PracticePlugin plugin = PracticePlugin.getInstance();
        org.bukkit.configuration.file.FileConfiguration hotbar = plugin.getHotbarConfig();

        if (hotbar != null && hotbar.contains("items")) {
            for (String key : hotbar.getConfigurationSection("items").getKeys(false)) {
                if (key.equals("toggle-players-hide")) continue; // Only give 'show' item by default
                
                String path = "items." + key + ".";
                String matName = hotbar.getString(path + "material");
                int data = hotbar.getInt(path + "data", 0);
                String name = hotbar.getString(path + "name");
                int slot = hotbar.getInt(path + "slot");

                org.bukkit.Material mat = org.bukkit.Material.getMaterial(matName);
                if (mat != null) {
                    org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(mat, 1, (short) data);
                    org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
                    if (name != null) {
                        meta.setDisplayName(org.bukkit.ChatColor.translateAlternateColorCodes('&', name));
                    }
                    item.setItemMeta(meta);
                    player.getInventory().setItem(slot, item);
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
        Player player = event.getPlayer();
        
        // Handle leaving match
        com.moha.practice.models.MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match != null) {
            plugin.getMatchManager().endMatch(match, match.getOpponent(player.getUniqueId()), true);
        }
        
        // Leave queue
        plugin.getQueueManager().removeFromQueue(player);
        
        // Save
        plugin.getPlayerManager().saveProfile(player.getUniqueId());
        
        plugin.getScoreboardManager().removeBoard(player);
        plugin.getPlayerManager().removeProfile(player.getUniqueId());
    }
}
