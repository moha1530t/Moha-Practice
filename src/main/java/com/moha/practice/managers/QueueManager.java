package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class QueueManager {

    private final PracticePlugin plugin;
    
    private final List<QueueEntry> unrankedQueue;
    private final List<QueueEntry> rankedQueue;

    public QueueManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.unrankedQueue = new LinkedList<>();
        this.rankedQueue = new LinkedList<>();
        
        startQueueTask();
    }

    public void addToQueue(Player player, KitType kit, boolean ranked) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats == null || stats.getState() != PlayerState.LOBBY) {
            player.sendMessage(ChatColor.RED + "You cannot join a queue right now.");
            return;
        }

        stats.setState(PlayerState.QUEUED);
        int elo = getElo(stats, kit);
        
        QueueEntry entry = new QueueEntry(player.getUniqueId(), kit, ranked, elo);
        if (ranked) {
            rankedQueue.add(entry);
        } else {
            unrankedQueue.add(entry);
        }
        
        String queueName = (ranked ? "Ranked " : "Unranked ") + kit.getDisplayName();
        player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("queue-joined").replace("%queue%", queueName));
    }

    public void removeFromQueue(Player player) {
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats != null && stats.getState() == PlayerState.QUEUED) {
            stats.setState(PlayerState.LOBBY);
        }
        
        unrankedQueue.removeIf(entry -> entry.getUuid().equals(player.getUniqueId()));
        rankedQueue.removeIf(entry -> entry.getUuid().equals(player.getUniqueId()));
        
        player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("queue-left"));
    }

    public boolean isQueued(UUID uuid) {
        return unrankedQueue.stream().anyMatch(e -> e.getUuid().equals(uuid)) || 
               rankedQueue.stream().anyMatch(e -> e.getUuid().equals(uuid));
    }

    private int getElo(PlayerStats stats, KitType kit) {
        switch (kit) {
            case SUMO: return stats.getSumoElo();
            case BEDFIGHT: return stats.getBedfightElo();
            case FIREBALL_FIGHT: return stats.getFireballElo();
            default: return 1000;
        }
    }

    private void startQueueTask() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            processQueue(unrankedQueue);
            processQueue(rankedQueue);
        }, 20L, 20L); // run every second
    }

    private void processQueue(List<QueueEntry> queue) {
        if (queue.size() < 2) return;

        Iterator<QueueEntry> iterator = queue.iterator();
        while (iterator.hasNext()) {
            QueueEntry p1 = iterator.next();
            
            QueueEntry p2 = findMatch(p1, queue);
            if (p2 != null) {
                queue.remove(p1);
                queue.remove(p2);
                
                // Switch to main thread to start match
                Bukkit.getScheduler().runTask(plugin, () -> {
                    plugin.getMatchManager().startMatch(p1.getUuid(), p2.getUuid(), p1.getKit(), p1.isRanked());
                });
                
                // Break out of iterator since we modified the collection outside the iterator.
                // It will be re-run next second anyway.
                break;
            } else {
                p1.incrementRange();
            }
        }
    }

    private QueueEntry findMatch(QueueEntry p1, List<QueueEntry> queue) {
        for (QueueEntry p2 : queue) {
            if (p1.getUuid().equals(p2.getUuid())) continue;
            if (p1.getKit() != p2.getKit()) continue;
            
            if (p1.isRanked()) {
                int eloDiff = Math.abs(p1.getElo() - p2.getElo());
                if (eloDiff <= p1.getRange() || eloDiff <= p2.getRange()) {
                    return p2;
                }
            } else {
                return p2;
            }
        }
        return null;
    }

    public int getQueueCount(KitType kit, boolean ranked) {
        if (ranked) {
            return (int) rankedQueue.stream().filter(e -> e.getKit() == kit).count();
        } else {
            return (int) unrankedQueue.stream().filter(e -> e.getKit() == kit).count();
        }
    }

    private static class QueueEntry {
        private final UUID uuid;
        private final KitType kit;
        private final boolean ranked;
        private final int elo;
        private int range;

        public QueueEntry(UUID uuid, KitType kit, boolean ranked, int elo) {
            this.uuid = uuid;
            this.kit = kit;
            this.ranked = ranked;
            this.elo = elo;
            this.range = 50; // Initial elo range
        }

        public UUID getUuid() { return uuid; }
        public KitType getKit() { return kit; }
        public boolean isRanked() { return ranked; }
        public int getElo() { return elo; }
        public int getRange() { return range; }
        public void incrementRange() { this.range += 10; }
    }
}
