package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

public class KitManager {

    private final PracticePlugin plugin;

    public KitManager(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void giveKit(Player player, KitType type, boolean isRedTeam) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));

        if (type == KitType.SUMO) {
            // Fists only
            return;
        }

        if (type == KitType.BEDFIGHT || type == KitType.FIREBALL_FIGHT) {
            Color teamColor = isRedTeam ? Color.RED : Color.BLUE;
            byte woolData = isRedTeam ? (byte) 14 : (byte) 11; // 14=red, 11=blue

            // Armor
            player.getInventory().setHelmet(getColoredArmor(Material.LEATHER_HELMET, teamColor));
            player.getInventory().setChestplate(getColoredArmor(Material.LEATHER_CHESTPLATE, teamColor));
            player.getInventory().setLeggings(getColoredArmor(Material.LEATHER_LEGGINGS, teamColor));
            player.getInventory().setBoots(getColoredArmor(Material.LEATHER_BOOTS, teamColor));

            org.bukkit.configuration.ConfigurationSection section = plugin.getItemsConfig().getConfigurationSection("kits." + type.name());
            if (section == null) return;
            
            com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
            java.util.Map<String, Integer> layout = (stats != null && stats.getCustomKits().containsKey(type)) ? stats.getCustomKits().get(type) : new java.util.HashMap<>();

            for (String key : section.getKeys(false)) {
                org.bukkit.configuration.ConfigurationSection itemSec = section.getConfigurationSection(key);
                if (itemSec == null) continue;

                String matName = itemSec.getString("material");
                if (matName == null) continue;

                Material material = Material.matchMaterial(matName);
                if (material == null) continue;

                int amount = itemSec.getInt("amount", 1);
                ItemStack item = new ItemStack(material, amount);

                if (material == Material.WOOL) {
                    item.setDurability(woolData);
                }

                if (itemSec.contains("enchantments")) {
                    for (String enchantString : itemSec.getStringList("enchantments")) {
                        String[] parts = enchantString.split(":");
                        if (parts.length == 2) {
                            try {
                                org.bukkit.enchantments.Enchantment enchant = org.bukkit.enchantments.Enchantment.getByName(parts[0]);
                                int level = Integer.parseInt(parts[1]);
                                if (enchant != null) item.addUnsafeEnchantment(enchant, level);
                            } catch (Exception ignored) {}
                        }
                    }
                }
                
                int slot = layout.getOrDefault(key, itemSec.getInt("default-slot", 0));
                if (slot >= 0 && slot < 36) {
                    player.getInventory().setItem(slot, item);
                }
            }
        }
    }

    private ItemStack getColoredArmor(Material material, Color color) {
        ItemStack item = new ItemStack(material);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        if (meta != null) {
            meta.setColor(color);
            item.setItemMeta(meta);
        }
        return item;
    }
}
