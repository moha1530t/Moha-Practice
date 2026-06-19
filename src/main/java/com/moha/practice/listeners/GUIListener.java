package com.moha.practice.listeners;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class GUIListener implements Listener {

    private final PracticePlugin plugin;

    public GUIListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void openGamemodeMenu(Player player, String title) {
        org.bukkit.configuration.file.FileConfiguration gamesConfig = plugin.getGamesConfig();
        int size = gamesConfig.getInt("gui.size", 27);
        Inventory inv = Bukkit.createInventory(null, size, title);

        if (gamesConfig.contains("gui.decorations")) {
            for (String key : gamesConfig.getConfigurationSection("gui.decorations").getKeys(false)) {
                String path = "gui.decorations." + key;
                Material mat = Material.matchMaterial(gamesConfig.getString(path + ".material", "STAINED_GLASS_PANE"));
                if (mat == null) continue;
                short data = (short) gamesConfig.getInt(path + ".data", 15);
                String name = ChatColor.translateAlternateColorCodes('&', gamesConfig.getString(path + ".name", " "));
                
                ItemStack item = new ItemStack(mat, 1, data);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(name);
                item.setItemMeta(meta);

                for (Integer slot : gamesConfig.getIntegerList(path + ".slots")) {
                    if (slot >= 0 && slot < size) {
                        inv.setItem(slot, item);
                    }
                }
            }
        }

        if (gamesConfig.contains("games")) {
            for (String gameKey : gamesConfig.getConfigurationSection("games").getKeys(false)) {
                String path = "games." + gameKey + ".icon";
                if (!gamesConfig.contains(path)) continue;

                Material mat = Material.matchMaterial(gamesConfig.getString(path + ".material", "BED"));
                if (mat == null) continue;
                
                String name = ChatColor.translateAlternateColorCodes('&', gamesConfig.getString(path + ".name", gameKey));
                int slot = gamesConfig.getInt(path + ".slot", -1);
                
                if (slot >= 0 && slot < size) {
                    ItemStack item = new ItemStack(mat);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(name);
                    
                    if (gamesConfig.contains(path + ".lore")) {
                        java.util.List<String> lore = new java.util.ArrayList<>();
                        for (String l : gamesConfig.getStringList(path + ".lore")) {
                            lore.add(ChatColor.translateAlternateColorCodes('&', l));
                        }
                        meta.setLore(lore);
                    }
                    
                    item.setItemMeta(meta);
                    inv.setItem(slot, item);
                }
            }
        }

        player.openInventory(inv);
    }

    private static ItemStack createItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT")) return;
        
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        
        String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        String unrankedName = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getHotbarConfig().getString("items.unranked.name", "Unranked Queues")));
        String rankedName = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getHotbarConfig().getString("items.ranked.name", "Ranked Queues")));
        String editKitName = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getHotbarConfig().getString("items.edit-kit.name", "Edit Kits")));
        String showName = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getHotbarConfig().getString("items.toggle-players-show.name", "Toggle Players (Show)")));
        String hideName = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', plugin.getHotbarConfig().getString("items.toggle-players-hide.name", "Toggle Players (Hide)")));

        if (name != null && name.equals(unrankedName)) {
            event.setCancelled(true);
            openGamemodeMenu(event.getPlayer(), "Unranked Queues");
        } else if (name != null && name.equals(rankedName)) {
            event.setCancelled(true);
            openGamemodeMenu(event.getPlayer(), "Ranked Queues");
        } else if (name != null && name.equals(editKitName)) {
            event.setCancelled(true);
            openGamemodeMenu(event.getPlayer(), "Kit Editor");
        } else if (name != null && name.contains("Leave Queue")) {
            event.setCancelled(true);
            plugin.getQueueManager().removeFromQueue(event.getPlayer());
            // Re-give lobby items
            com.moha.practice.listeners.PlayerConnectionListener.giveLobbyItems(event.getPlayer());
        } else if (name != null && (name.equals(showName) || name.equals(hideName))) {
            event.setCancelled(true);
            String perm = plugin.getConfig().getString("toggle-players-permission", "blyx.gold");
            if (!event.getPlayer().hasPermission(perm)) {
                String msg = plugin.getMessageManager().getMessageWithPrefix("toggle-players-permission").replace("%permission%", perm);
                event.getPlayer().sendMessage(msg);
                return;
            }
            if (name.equals(showName)) {
                ItemMeta meta = item.getItemMeta();
                String newName = plugin.getHotbarConfig().getString("items.toggle-players-hide.name", "&cToggle Players (Hide)");
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', newName));
                item.setItemMeta(meta);
                item.setDurability((short) plugin.getHotbarConfig().getInt("items.toggle-players-hide.data", 8));
                for (Player p : Bukkit.getOnlinePlayers()) {
                    event.getPlayer().hidePlayer(p);
                }
                event.getPlayer().sendMessage(plugin.getMessageManager().getMessageWithPrefix("toggle-players-hide"));
            } else {
                ItemMeta meta = item.getItemMeta();
                String newName = plugin.getHotbarConfig().getString("items.toggle-players-show.name", "&aToggle Players (Show)");
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', newName));
                item.setItemMeta(meta);
                item.setDurability((short) plugin.getHotbarConfig().getInt("items.toggle-players-show.data", 10));
                for (Player p : Bukkit.getOnlinePlayers()) {
                    event.getPlayer().showPlayer(p);
                }
                event.getPlayer().sendMessage(plugin.getMessageManager().getMessageWithPrefix("toggle-players-show"));
            }
        } else if (name.contains("Play Again")) {
            event.setCancelled(true);
            Player player = event.getPlayer();
            com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
            if (stats != null && stats.getLastKit() != null) {
                // If they are in a match that is ENDING, remove them from it visually or reset them
                com.moha.practice.models.MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
                if (match != null && match.getState() == com.moha.practice.enums.MatchState.ENDING) {
                    plugin.getMatchManager().resetMatch(match);
                }
                
                // If they are in lobby, add to queue
                if (stats.getState() == com.moha.practice.enums.PlayerState.LOBBY) {
                    plugin.getQueueManager().addToQueue(player, stats.getLastKit(), stats.isLastRanked());
                    // Give leave item
                    player.getInventory().clear();
                    player.getInventory().setItem(8, createItem(Material.REDSTONE, ChatColor.RED + "Leave Queue"));
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        
        if (stats != null && (stats.getState() == com.moha.practice.enums.PlayerState.LOBBY || stats.getState() == com.moha.practice.enums.PlayerState.QUEUED)) {
            if (!player.hasPermission("blyx.admin")) {
                event.setCancelled(true);
            }
        }

        String title = event.getInventory().getTitle();
        if (title != null && (title.equals("Unranked Queues") || title.equals("Ranked Queues") || title.equals("Kit Editor"))) {
            event.setCancelled(true);
            
            ItemStack item = event.getCurrentItem();
            if (item == null || item.getType() == Material.AIR) return;
            
            KitType kit = null;
            for (String gameKey : plugin.getGamesConfig().getConfigurationSection("games").getKeys(false)) {
                String path = "games." + gameKey + ".icon";
                Material mat = Material.matchMaterial(plugin.getGamesConfig().getString(path + ".material", "BED"));
                String name = ChatColor.translateAlternateColorCodes('&', plugin.getGamesConfig().getString(path + ".name", gameKey));
                
                if (item.getType() == mat && item.hasItemMeta() && item.getItemMeta().getDisplayName().equals(name)) {
                    try {
                        kit = KitType.valueOf(gameKey);
                    } catch (Exception ignored) {}
                    break;
                }
            }
            
            if (kit != null) {
                if (title.equals("Kit Editor")) {
                    openKitEditorMode(player, kit);
                } else {
                    boolean ranked = title.equals("Ranked Queues");
                    player.closeInventory();
                    plugin.getQueueManager().addToQueue(player, kit, ranked);
                    
                    // Give leave item
                    player.getInventory().clear();
                    player.getInventory().setItem(8, createItem(Material.REDSTONE, ChatColor.RED + "Leave Queue"));
                }
            }
        } else if (title != null && title.startsWith("Editing: ")) {
            if (event.getClickedInventory() != null && event.getClickedInventory().getTitle() != null && event.getClickedInventory().getTitle().startsWith("Editing: ")) {
                event.setCancelled(true);
                ItemStack item = event.getCurrentItem();
                if (item != null && item.getType() == Material.EMERALD_BLOCK) {
                    String kitStr = title.replace("Editing: ", "");
                    try {
                        KitType kit = KitType.valueOf(kitStr);
                        saveCustomKit(player, kit);
                        player.sendMessage(ChatColor.GREEN + "Kit layout saved for " + kitStr + "!");
                        player.closeInventory(); // Triggers close event to reset lobby items
                    } catch (Exception ignored) {}
                } else if (item != null && item.getType() == Material.REDSTONE_BLOCK) {
                    player.sendMessage(ChatColor.RED + "Kit editing cancelled.");
                    player.closeInventory();
                }
            }
        }
    }

    private void openKitEditorMode(Player player, KitType kit) {
        if (kit == KitType.SUMO) {
            player.sendMessage(ChatColor.RED + "Sumo uses fists only, so there is no kit to edit!");
            player.closeInventory();
            return;
        }

        Inventory inv = Bukkit.createInventory(null, 9, "Editing: " + kit.name());
        
        ItemStack save = new ItemStack(Material.EMERALD_BLOCK);
        ItemMeta saveMeta = save.getItemMeta();
        saveMeta.setDisplayName(ChatColor.GREEN + "Save Layout");
        save.setItemMeta(saveMeta);
        
        ItemStack cancel = new ItemStack(Material.REDSTONE_BLOCK);
        ItemMeta cancelMeta = cancel.getItemMeta();
        cancelMeta.setDisplayName(ChatColor.RED + "Cancel");
        cancel.setItemMeta(cancelMeta);
        
        inv.setItem(3, save);
        inv.setItem(5, cancel);
        
        player.getInventory().clear();
        plugin.getKitManager().giveKit(player, kit, true);
        
        player.openInventory(inv);
    }

    private void saveCustomKit(Player player, KitType kit) {
        org.bukkit.configuration.ConfigurationSection section = plugin.getItemsConfig().getConfigurationSection("kits." + kit.name());
        if (section == null) return;

        java.util.Map<String, Integer> layout = new java.util.HashMap<>();
        
        for (String key : section.getKeys(false)) {
            org.bukkit.configuration.ConfigurationSection itemSec = section.getConfigurationSection(key);
            if (itemSec == null) continue;
            
            Material mat = Material.matchMaterial(itemSec.getString("material"));
            if (mat == null) continue;
            
            for (int i = 0; i < 36; i++) {
                ItemStack item = player.getInventory().getItem(i);
                if (item != null && item.getType() == mat) {
                    layout.put(key, i);
                    break;
                }
            }
        }
        
        com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats != null) {
            stats.getCustomKits().put(kit, layout);
            plugin.getPlayerManager().saveProfile(player.getUniqueId());
        }
    }

    @EventHandler
    public void onInventoryClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        if (event.getInventory().getTitle() != null && event.getInventory().getTitle().startsWith("Editing: ")) {
            Player player = (Player) event.getPlayer();
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
                if (stats != null && stats.getState() == com.moha.practice.enums.PlayerState.LOBBY) {
                    com.moha.practice.listeners.PlayerConnectionListener.giveLobbyItems(player);
                }
            }, 1L);
        }
    }

    @EventHandler
    public void onDrop(org.bukkit.event.player.PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        com.moha.practice.models.PlayerStats stats = plugin.getPlayerManager().getProfile(player.getUniqueId());
        if (stats != null && (stats.getState() == com.moha.practice.enums.PlayerState.LOBBY || stats.getState() == com.moha.practice.enums.PlayerState.QUEUED)) {
            if (!player.hasPermission("blyx.admin")) {
                event.setCancelled(true);
            }
        }
    }
}
