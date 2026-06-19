package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.models.PlayerStats;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {

    private final PracticePlugin plugin;
    private final Map<UUID, PlayerStats> profiles;

    public PlayerManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.profiles = new ConcurrentHashMap<>();
    }

    public PlayerStats getProfile(UUID uuid) {
        return profiles.get(uuid);
    }

    public void createProfile(UUID uuid, String name) {
        if (!profiles.containsKey(uuid)) {
            profiles.put(uuid, new PlayerStats(uuid, name));
        }
    }

    public void removeProfile(UUID uuid) {
        profiles.remove(uuid);
    }

    public void loadProfile(Player player) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerStats stats = new PlayerStats(player.getUniqueId(), player.getName());

            MongoCollection<Document> collection = plugin.getDatabaseManager().getPlayersCollection();
            Document doc = collection.find(Filters.eq("_id", player.getUniqueId().toString())).first();

            if (doc != null) {
                stats.setName(doc.getString("name"));
                stats.setSumoElo(doc.getInteger("sumo_elo", 1000));
                stats.setBedfightElo(doc.getInteger("bedfight_elo", 1000));
                stats.setFireballElo(doc.getInteger("fireball_elo", 1000));
                stats.setWins(doc.getInteger("wins", 0));
                stats.setLosses(doc.getInteger("losses", 0));
                stats.setKills(doc.getInteger("kills", 0));
                stats.setDeaths(doc.getInteger("deaths", 0));
                stats.setBestStreak(doc.getInteger("best_streak", 0));
                stats.setCurrentStreak(doc.getInteger("current_streak", 0));
                
                Document customKitsDoc = (Document) doc.get("custom_kits");
                if (customKitsDoc != null) {
                    for (String kitKey : customKitsDoc.keySet()) {
                        try {
                            com.moha.practice.enums.KitType kit = com.moha.practice.enums.KitType.valueOf(kitKey);
                            Document kitDoc = (Document) customKitsDoc.get(kitKey);
                            java.util.Map<String, Integer> slotMap = new java.util.HashMap<>();
                            for (String itemKey : kitDoc.keySet()) {
                                slotMap.put(itemKey, kitDoc.getInteger(itemKey));
                            }
                            stats.getCustomKits().put(kit, slotMap);
                        } catch (IllegalArgumentException e) {
                            // Ignored unknown kit
                        }
                    }
                }
            } else {
                // Insert new player
                Document newDoc = new Document("_id", player.getUniqueId().toString())
                        .append("name", player.getName())
                        .append("sumo_elo", 1000)
                        .append("bedfight_elo", 1000)
                        .append("fireball_elo", 1000)
                        .append("wins", 0)
                        .append("losses", 0)
                        .append("kills", 0)
                        .append("deaths", 0)
                        .append("best_streak", 0)
                        .append("current_streak", 0)
                        .append("custom_kits", new Document());
                collection.insertOne(newDoc);
            }

            profiles.put(player.getUniqueId(), stats);
        });
    }

    public void saveProfile(UUID uuid) {
        PlayerStats stats = profiles.get(uuid);
        if (stats == null) return;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            MongoCollection<Document> collection = plugin.getDatabaseManager().getPlayersCollection();

            Document updateDoc = new Document("name", stats.getName())
                    .append("sumo_elo", stats.getSumoElo())
                    .append("bedfight_elo", stats.getBedfightElo())
                    .append("fireball_elo", stats.getFireballElo())
                    .append("wins", stats.getWins())
                    .append("losses", stats.getLosses())
                    .append("kills", stats.getKills())
                    .append("deaths", stats.getDeaths())
                    .append("best_streak", stats.getBestStreak())
                    .append("current_streak", stats.getCurrentStreak());

            Document customKitsDoc = new Document();
            for (java.util.Map.Entry<com.moha.practice.enums.KitType, java.util.Map<String, Integer>> entry : stats.getCustomKits().entrySet()) {
                Document kitDoc = new Document();
                for (java.util.Map.Entry<String, Integer> slotEntry : entry.getValue().entrySet()) {
                    kitDoc.put(slotEntry.getKey(), slotEntry.getValue());
                }
                customKitsDoc.put(entry.getKey().name(), kitDoc);
            }
            updateDoc.append("custom_kits", customKitsDoc);

            Document update = new Document("$set", updateDoc);

            collection.updateOne(Filters.eq("_id", uuid.toString()), update, new UpdateOptions().upsert(true));
        });
    }
}
