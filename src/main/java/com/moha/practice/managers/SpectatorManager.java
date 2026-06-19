package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.MatchInfo;
import com.moha.practice.models.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

public class SpectatorManager {

    private final PracticePlugin plugin;

    public SpectatorManager(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void spectatePlayer(Player spectator, Player target) {
        PlayerStats specStats = plugin.getPlayerManager().getProfile(spectator.getUniqueId());
        if (specStats == null || specStats.getState() != PlayerState.LOBBY) {
            spectator.sendMessage(ChatColor.RED + "You can only spectate while in the lobby.");
            return;
        }

        PlayerStats targetStats = plugin.getPlayerManager().getProfile(target.getUniqueId());
        if (targetStats == null || targetStats.getState() != PlayerState.FIGHTING) {
            spectator.sendMessage(ChatColor.RED + "That player is not in a match.");
            return;
        }

        MatchInfo match = plugin.getMatchManager().getMatch(target.getUniqueId());
        if (match == null) {
            spectator.sendMessage(ChatColor.RED + "Could not find their match.");
            return;
        }

        specStats.setState(PlayerState.SPECTATING);
        
        spectator.getInventory().clear();
        spectator.getInventory().setArmorContents(null);
        spectator.setAllowFlight(true);
        spectator.setFlying(true);
        
        spectator.teleport(target.getLocation());
        
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.hidePlayer(spectator);
        }

        spectator.sendMessage(ChatColor.GREEN + "You are now spectating " + target.getName() + ".");
        
        // Give leave item
        // spectator.getInventory().setItem(8, leaveItem);
    }

    public void leaveSpectating(Player spectator) {
        PlayerStats specStats = plugin.getPlayerManager().getProfile(spectator.getUniqueId());
        if (specStats != null && specStats.getState() == PlayerState.SPECTATING) {
            specStats.setState(PlayerState.LOBBY);
            
            spectator.setFlying(false);
            spectator.setAllowFlight(false);
            
            org.bukkit.Location spawn = plugin.getSpawnLocation();
            spectator.teleport(spawn);
            
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showPlayer(spectator);
            }
            
            spectator.sendMessage(ChatColor.GREEN + "You are no longer spectating.");
        }
    }
}
