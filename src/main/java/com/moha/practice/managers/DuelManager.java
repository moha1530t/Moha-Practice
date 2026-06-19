package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.PlayerStats;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DuelManager {

    private final PracticePlugin plugin;
    // Target UUID -> Map of Sender UUID to KitType
    private final Map<UUID, Map<UUID, KitType>> requests;

    public DuelManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.requests = new ConcurrentHashMap<>();
    }

    public void sendDuelRequest(Player sender, Player target, KitType kit) {
        PlayerStats senderStats = plugin.getPlayerManager().getProfile(sender.getUniqueId());
        PlayerStats targetStats = plugin.getPlayerManager().getProfile(target.getUniqueId());

        if (senderStats == null || targetStats == null) return;

        if (senderStats.getState() != PlayerState.LOBBY) {
            sender.sendMessage(ChatColor.RED + "You cannot send duel requests right now.");
            return;
        }

        if (targetStats.getState() != PlayerState.LOBBY) {
            sender.sendMessage(ChatColor.RED + "That player is busy.");
            return;
        }

        requests.putIfAbsent(target.getUniqueId(), new ConcurrentHashMap<>());
        requests.get(target.getUniqueId()).put(sender.getUniqueId(), kit);

        sender.sendMessage(ChatColor.GREEN + "Sent a " + kit.getDisplayName() + " duel request to " + target.getName() + ".");
        
        target.sendMessage(ChatColor.AQUA + "--- Duel Request ---");
        target.sendMessage(ChatColor.GRAY + sender.getName() + " has challenged you to a " + kit.getDisplayName() + " duel.");
        target.sendMessage(ChatColor.GRAY + "Type " + ChatColor.GREEN + "/accept " + sender.getName() + ChatColor.GRAY + " to accept.");
    }

    public void acceptDuel(Player acceptor, Player sender) {
        if (!requests.containsKey(acceptor.getUniqueId()) || !requests.get(acceptor.getUniqueId()).containsKey(sender.getUniqueId())) {
            acceptor.sendMessage(ChatColor.RED + "You do not have a pending request from that player.");
            return;
        }

        KitType kit = requests.get(acceptor.getUniqueId()).get(sender.getUniqueId());
        requests.get(acceptor.getUniqueId()).remove(sender.getUniqueId());

        PlayerStats senderStats = plugin.getPlayerManager().getProfile(sender.getUniqueId());
        PlayerStats acceptorStats = plugin.getPlayerManager().getProfile(acceptor.getUniqueId());

        if (senderStats.getState() != PlayerState.LOBBY) {
            acceptor.sendMessage(ChatColor.RED + "That player is no longer available.");
            return;
        }

        if (acceptorStats.getState() != PlayerState.LOBBY) {
            acceptor.sendMessage(ChatColor.RED + "You are not in the lobby.");
            return;
        }

        acceptor.sendMessage(ChatColor.GREEN + "You accepted the duel request.");
        sender.sendMessage(ChatColor.GREEN + acceptor.getName() + " accepted your duel request.");

        plugin.getMatchManager().startMatch(sender.getUniqueId(), acceptor.getUniqueId(), kit, false);
    }
}
