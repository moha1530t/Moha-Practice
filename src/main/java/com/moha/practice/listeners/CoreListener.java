package com.moha.practice.listeners;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.PlayerStats;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerAchievementAwardedEvent;

public class CoreListener implements Listener {

    private final PracticePlugin plugin;

    public CoreListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
            return;
        }
        
        Player player = (Player) event.getEntity();
        
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats == null || stats.getState() != PlayerState.FIGHTING) {
            event.setCancelled(true); // No damage in lobby
            if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
                org.bukkit.Location spawn = plugin.getSpawnLocation();
                player.teleport(spawn);
            }
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(event.getPlayer().getUniqueId());
        if (stats == null || stats.getState() != PlayerState.FIGHTING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(event.getPlayer().getUniqueId());
        if (stats == null || stats.getState() != PlayerState.FIGHTING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBreakLobby(BlockBreakEvent event) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(event.getPlayer().getUniqueId());
        if (stats == null || stats.getState() != PlayerState.FIGHTING) {
            if (!event.getPlayer().hasPermission("mohapractice.admin")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockPlaceLobby(BlockPlaceEvent event) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(event.getPlayer().getUniqueId());
        if (stats == null || stats.getState() != PlayerState.FIGHTING) {
            if (!event.getPlayer().hasPermission("mohapractice.admin")) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onAchievement(PlayerAchievementAwardedEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onWeather(org.bukkit.event.weather.WeatherChangeEvent event) {
        if (event.toWeatherState()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMobSpawn(org.bukkit.event.entity.CreatureSpawnEvent event) {
        if (event.getSpawnReason() != org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
        }
    }
}
