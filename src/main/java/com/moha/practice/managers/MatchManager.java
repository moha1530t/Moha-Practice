package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.enums.MatchState;
import com.moha.practice.enums.PlayerState;
import com.moha.practice.models.ArenaInstance;
import com.moha.practice.models.MatchInfo;
import com.moha.practice.models.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MatchManager {

    private final PracticePlugin plugin;
    private final ConcurrentHashMap<UUID, MatchInfo> matches; // Player UUID -> MatchInfo

    public MatchManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.matches = new ConcurrentHashMap<>();
    }

    public MatchInfo getMatch(UUID uuid) {
        return matches.get(uuid);
    }

    public List<MatchInfo> getActiveMatches() {
        List<MatchInfo> uniqueMatches = new ArrayList<>();
        for (MatchInfo match : matches.values()) {
            if (!uniqueMatches.contains(match)) {
                uniqueMatches.add(match);
            }
        }
        return uniqueMatches;
    }

    public void startMatch(UUID p1, UUID p2, KitType kit, boolean ranked) {
        Player player1 = Bukkit.getPlayer(p1);
        Player player2 = Bukkit.getPlayer(p2);

        if (player1 == null || player2 == null) {
            if (player1 != null) player1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("opponent-offline"));
            if (player2 != null) player2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("opponent-offline"));
            
            // Revert state to Lobby
            if (player1 != null) plugin.getPlayerManager().getProfile(p1).setState(PlayerState.LOBBY);
            if (player2 != null) plugin.getPlayerManager().getProfile(p2).setState(PlayerState.LOBBY);
            return;
        }

        ArenaInstance arena = plugin.getArenaManager().getFirstFreeInstance(kit);
        if (arena == null) {
            player1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("arena-full"));
            player2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("arena-full"));
            
            plugin.getPlayerManager().getProfile(p1).setState(PlayerState.LOBBY);
            plugin.getPlayerManager().getProfile(p2).setState(PlayerState.LOBBY);
            return;
        }

        arena.setInUse(true);

        // Clear dropped items in the arena bounds
        if (arena.getPos1() != null && arena.getPos2() != null && arena.getPos1().getWorld() != null) {
            double minX = Math.min(arena.getPos1().getX(), arena.getPos2().getX());
            double maxX = Math.max(arena.getPos1().getX(), arena.getPos2().getX());
            double minZ = Math.min(arena.getPos1().getZ(), arena.getPos2().getZ());
            double maxZ = Math.max(arena.getPos1().getZ(), arena.getPos2().getZ());
            
            for (org.bukkit.entity.Entity entity : arena.getPos1().getWorld().getEntitiesByClass(org.bukkit.entity.Item.class)) {
                org.bukkit.Location loc = entity.getLocation();
                if (loc.getX() >= minX && loc.getX() <= maxX && loc.getZ() >= minZ && loc.getZ() <= maxZ) {
                    entity.remove();
                }
            }
        }

        MatchInfo match = new MatchInfo(p1, p2, arena, kit, ranked);
        matches.put(p1, match);
        matches.put(p2, match);

        PlayerStats stats1 = plugin.getPlayerManager().getProfile(p1);
        PlayerStats stats2 = plugin.getPlayerManager().getProfile(p2);

        stats1.setState(PlayerState.FIGHTING);
        stats2.setState(PlayerState.FIGHTING);

        // Teleport
        player1.teleport(arena.getSpawn1());
        player2.teleport(arena.getSpawn2());

        // Give kits
        plugin.getKitManager().giveKit(player1, kit, true); // True = Red
        plugin.getKitManager().giveKit(player2, kit, false); // False = Blue

        // Hide other players, show each other
        for (Player p : Bukkit.getOnlinePlayers()) {
            player1.hidePlayer(p);
            player2.hidePlayer(p);
        }
        player1.showPlayer(player2);
        player2.showPlayer(player1);



        player1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-found").replace("%opponent%", player2.getName()));
        player2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-found").replace("%opponent%", player1.getName()));

        startCountdown(match);
    }

    private void startCountdown(MatchInfo match) {
        match.setState(MatchState.STARTING);

        new BukkitRunnable() {
            int time = 5;

            @Override
            public void run() {
                Player p1 = Bukkit.getPlayer(match.getPlayer1());
                Player p2 = Bukkit.getPlayer(match.getPlayer2());

                if (p1 == null || p2 == null || match.getState() != MatchState.STARTING) {
                    endMatch(match, p1 != null ? p1.getUniqueId() : (p2 != null ? p2.getUniqueId() : null), true);
                    cancel();
                    return;
                }

                if (time > 0) {
                    p1.sendTitle(ChatColor.YELLOW + String.valueOf(time), "");
                    p2.sendTitle(ChatColor.YELLOW + String.valueOf(time), "");
                    p1.playSound(p1.getLocation(), org.bukkit.Sound.CLICK, 1f, 1f);
                    p2.playSound(p2.getLocation(), org.bukkit.Sound.CLICK, 1f, 1f);
                } else {
                    p1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("fight-start"));
                    p2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("fight-start"));
                    p1.sendTitle(ChatColor.GREEN + "Fight!", "");
                    p2.sendTitle(ChatColor.GREEN + "Fight!", "");
                    p1.playSound(p1.getLocation(), org.bukkit.Sound.NOTE_PLING, 1f, 2f);
                    p2.playSound(p2.getLocation(), org.bukkit.Sound.NOTE_PLING, 1f, 2f);
                    match.setState(MatchState.FIGHTING);
                    match.setStartTime(System.currentTimeMillis());
                    cancel();
                }
                time--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void endMatch(MatchInfo match, UUID winnerUUID, boolean disconnect) {
        if (match.getState() == MatchState.ENDING || match.getState() == MatchState.RESETTING) return;
        match.setState(MatchState.ENDING);

        match.setDuration((int) ((System.currentTimeMillis() - match.getStartTime()) / 1000));

        Player p1 = Bukkit.getPlayer(match.getPlayer1());
        Player p2 = Bukkit.getPlayer(match.getPlayer2());

        Player winner = null;
        Player loser = null;

        if (winnerUUID != null) {
            winner = Bukkit.getPlayer(winnerUUID);
            loser = Bukkit.getPlayer(match.getOpponent(winnerUUID));
        }

        if (winner != null) {
            winner.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-won"));
            winner.sendTitle(ChatColor.GOLD + "VICTORY", "");
            winner.playSound(winner.getLocation(), org.bukkit.Sound.LEVEL_UP, 1f, 1f);
            
            if (loser != null) {
                loser.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-lost"));
                loser.sendTitle(ChatColor.RED + "DEFEAT", "");
                loser.playSound(loser.getLocation(), org.bukkit.Sound.BAT_DEATH, 1f, 1f);
            }
            
            PlayerStats wStats = plugin.getPlayerManager().getProfile(winner.getUniqueId());
            PlayerStats lStats = plugin.getPlayerManager().getProfile(match.getOpponent(winner.getUniqueId()));

            if (wStats != null && lStats != null) {
                wStats.addWin();
                wStats.addKill();
                wStats.addStreak();
                
                lStats.addLoss();
                lStats.addDeath();
                lStats.resetStreak();

                if (match.isRanked()) {
                    int oldEloW = getElo(wStats, match.getKit());
                    int oldEloL = getElo(lStats, match.getKit());
                    
                    plugin.getEloManager().updateElo(wStats, lStats, match.getKit());
                    
                    int newEloW = getElo(wStats, match.getKit());
                    int newEloL = getElo(lStats, match.getKit());
                    
                    winner.sendMessage(ChatColor.AQUA + "Elo: " + oldEloW + " -> " + newEloW + " (" + (newEloW - oldEloW) + ")");
                    if (loser != null) loser.sendMessage(ChatColor.AQUA + "Elo: " + oldEloL + " -> " + newEloL + " (" + (newEloL - oldEloL) + ")");
                }
            }
            
            saveMatchHistory(match, winnerUUID);
        } else {
            if (p1 != null) p1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-draw"));
            if (p2 != null) p2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("match-draw"));
            saveMatchHistory(match, null);
        }

        org.bukkit.inventory.ItemStack playAgain = new org.bukkit.inventory.ItemStack(org.bukkit.Material.PAPER);
        org.bukkit.inventory.meta.ItemMeta playMeta = playAgain.getItemMeta();
        playMeta.setDisplayName(ChatColor.GREEN + "Play Again");
        playAgain.setItemMeta(playMeta);
        
        if (p1 != null) {
            p1.getInventory().clear();
            p1.getInventory().setItem(4, playAgain);
            PlayerStats stats = plugin.getPlayerManager().getProfile(p1.getUniqueId());
            if (stats != null) {
                stats.setLastKit(match.getKit());
                stats.setLastRanked(match.isRanked());
            }
        }
        if (p2 != null) {
            p2.getInventory().clear();
            p2.getInventory().setItem(4, playAgain);
            PlayerStats stats = plugin.getPlayerManager().getProfile(p2.getUniqueId());
            if (stats != null) {
                stats.setLastKit(match.getKit());
                stats.setLastRanked(match.isRanked());
            }
        }

        // Delay teleporting back to spawn
        new BukkitRunnable() {
            @Override
            public void run() {
                if (match.getState() == MatchState.ENDING) {
                    resetMatch(match);
                }
            }
        }.runTaskLater(plugin, 60L);
    }

    public void resetMatch(MatchInfo match) {
        match.setState(MatchState.RESETTING);

        Player p1 = Bukkit.getPlayer(match.getPlayer1());
        Player p2 = Bukkit.getPlayer(match.getPlayer2());

        if (p1 != null) resetPlayer(p1);
        if (p2 != null) resetPlayer(p2);

        matches.remove(match.getPlayer1());
        matches.remove(match.getPlayer2());

        // Restore blocks
        for (BlockState state : match.getPlacedBlocks()) {
            state.getBlock().setType(Material.AIR);
        }
        for (BlockState state : match.getBrokenBlocks()) {
            state.update(true, false);
        }
        
        match.getArena().setInUse(false);

        // Clear dropped items in the arena bounds
        if (match.getArena().getPos1() != null && match.getArena().getPos2() != null && match.getArena().getPos1().getWorld() != null) {
            double minX = Math.min(match.getArena().getPos1().getX(), match.getArena().getPos2().getX());
            double maxX = Math.max(match.getArena().getPos1().getX(), match.getArena().getPos2().getX());
            double minZ = Math.min(match.getArena().getPos1().getZ(), match.getArena().getPos2().getZ());
            double maxZ = Math.max(match.getArena().getPos1().getZ(), match.getArena().getPos2().getZ());
            
            for (org.bukkit.entity.Entity entity : match.getArena().getPos1().getWorld().getEntitiesByClass(org.bukkit.entity.Item.class)) {
                org.bukkit.Location loc = entity.getLocation();
                if (loc.getX() >= minX && loc.getX() <= maxX && loc.getZ() >= minZ && loc.getZ() <= maxZ) {
                    entity.remove();
                }
            }
            
            for (org.bukkit.entity.Entity entity : match.getArena().getPos1().getWorld().getEntitiesByClass(org.bukkit.entity.Arrow.class)) {
                org.bukkit.Location loc = entity.getLocation();
                if (loc.getX() >= minX && loc.getX() <= maxX && loc.getZ() >= minZ && loc.getZ() <= maxZ) {
                    entity.remove();
                }
            }
        }
    }

    private void resetPlayer(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        
        PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats != null) stats.setState(PlayerState.LOBBY);
        
        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        // Give spawn items
        com.moha.practice.listeners.PlayerConnectionListener.giveLobbyItems(player);
        
        // Teleport to spawn
        player.teleport(plugin.getSpawnLocation()); 
        
        // Unhide
        for (Player p : Bukkit.getOnlinePlayers()) {
            player.showPlayer(p);
        }
    }

    public void respawnInMatch(Player player, MatchInfo match) {
        if (player.getGameMode() == org.bukkit.GameMode.SPECTATOR) return;
        
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setFallDistance(0);
        player.setFireTicks(0);
        
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        
        boolean isP1 = player.getUniqueId().equals(match.getPlayer1());
        player.setGameMode(org.bukkit.GameMode.SPECTATOR);
        player.setVelocity(new org.bukkit.util.Vector(0, 0, 0));
        if (player.getLocation().getY() < 0) {
            org.bukkit.Location loc = player.getLocation();
            loc.setY(10);
            player.teleport(loc);
        }
        
        new BukkitRunnable() {
            int time = 5;
            @Override
            public void run() {
                if (!player.isOnline() || match.getState() != MatchState.FIGHTING) {
                    cancel();
                    return;
                }
                
                boolean bedBroken = isP1 ? match.isP1BedBroken() : match.isP2BedBroken();
                if (bedBroken) {
                    endMatch(match, match.getOpponent(player.getUniqueId()), false);
                    cancel();
                    return;
                }
                
                if (time > 0) {
                    player.sendMessage(ChatColor.YELLOW + "Respawning in " + time + "...");
                    player.playSound(player.getLocation(), org.bukkit.Sound.CLICK, 1f, 1f);
                } else {
                    player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                    player.teleport(isP1 ? match.getArena().getSpawn1() : match.getArena().getSpawn2());
                    plugin.getKitManager().giveKit(player, match.getKit(), isP1);
                    player.sendTitle(ChatColor.GREEN + "RESPAWNED", "");
                    cancel();
                }
                time--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private int getElo(PlayerStats stats, KitType kit) {
        switch (kit) {
            case SUMO: return stats.getSumoElo();
            case BEDFIGHT: return stats.getBedfightElo();
            case FIREBALL_FIGHT: return stats.getFireballElo();
            default: return 1000;
        }
    }

    private void saveMatchHistory(MatchInfo match, UUID winner) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            com.mongodb.client.MongoCollection<org.bson.Document> collection = plugin.getDatabaseManager().getMatchesCollection();
            
            org.bson.Document doc = new org.bson.Document("player1", match.getPlayer1().toString())
                    .append("player2", match.getPlayer2().toString())
                    .append("winner", winner != null ? winner.toString() : "NONE")
                    .append("kit", match.getKit().name())
                    .append("duration", match.getDuration())
                    .append("timestamp", System.currentTimeMillis());
            
            collection.insertOne(doc);
        });
    }
}
