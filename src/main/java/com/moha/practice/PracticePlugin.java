package com.moha.practice;

import com.moha.practice.managers.ArenaManager;
import com.moha.practice.managers.DatabaseManager;
import com.moha.practice.managers.DuelManager;
import com.moha.practice.managers.EloManager;
import com.moha.practice.managers.KitManager;
import com.moha.practice.managers.MatchManager;
import com.moha.practice.managers.PlayerManager;
import com.moha.practice.managers.QueueManager;
import com.moha.practice.managers.ScoreboardManager;
import com.moha.practice.managers.SpectatorManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class PracticePlugin extends JavaPlugin {

    private static PracticePlugin instance;

    private DatabaseManager databaseManager;
    private PlayerManager playerManager;
    private KitManager kitManager;
    private ArenaManager arenaManager;
    private MatchManager matchManager;
    private QueueManager queueManager;
    private EloManager eloManager;
    private ScoreboardManager scoreboardManager;
    private DuelManager duelManager;
    private SpectatorManager spectatorManager;
    private com.moha.practice.managers.MessageManager messageManager;

    private org.bukkit.configuration.file.FileConfiguration gamesConfig;
    private org.bukkit.configuration.file.FileConfiguration arenasConfig;
    private org.bukkit.configuration.file.FileConfiguration scoreboardsConfig;
    private org.bukkit.configuration.file.FileConfiguration hotbarConfig;
    private org.bukkit.configuration.file.FileConfiguration itemsConfig;
    private java.io.File arenasFile;

    @Override
    public void onEnable() {
        instance = this;
        // Load configurations
        saveDefaultConfig();
        loadGamesConfig();

        getLogger().info("Loading Database...");
        databaseManager = new DatabaseManager(this);

        getLogger().info("Initializing Managers...");
        eloManager = new EloManager(this);
        kitManager = new KitManager(this);
        playerManager = new PlayerManager(this);
        arenaManager = new ArenaManager(this);
        matchManager = new MatchManager(this);
        queueManager = new QueueManager(this);
        scoreboardManager = new ScoreboardManager(this);
        duelManager = new DuelManager(this);
        spectatorManager = new SpectatorManager(this);
        messageManager = new com.moha.practice.managers.MessageManager(this);

        getLogger().info("Registering Listeners...");
        getServer().getPluginManager().registerEvents(new com.moha.practice.listeners.PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new com.moha.practice.listeners.CoreListener(this), this);
        getServer().getPluginManager().registerEvents(new com.moha.practice.listeners.MatchListener(this), this);
        getServer().getPluginManager().registerEvents(new com.moha.practice.listeners.GUIListener(this), this);

        getLogger().info("Registering Commands...");
        com.moha.practice.commands.ArenaCommand arenaCmd = new com.moha.practice.commands.ArenaCommand(this);
        getCommand("arena").setExecutor(arenaCmd);

        com.moha.practice.commands.QueueCommand queueCmd = new com.moha.practice.commands.QueueCommand(this);
        getCommand("queue").setExecutor(queueCmd);
        getCommand("leavequeue").setExecutor(queueCmd);
        getCommand("queues").setExecutor(queueCmd);

        com.moha.practice.commands.DuelCommand duelCmd = new com.moha.practice.commands.DuelCommand(this);
        getCommand("duel").setExecutor(duelCmd);
        getCommand("accept").setExecutor(duelCmd);

        com.moha.practice.commands.StatsCommand statsCmd = new com.moha.practice.commands.StatsCommand(this);
        getCommand("stats").setExecutor(statsCmd);
        getCommand("elo").setExecutor(statsCmd);

        com.moha.practice.commands.SpawnCommand spawnCmd = new com.moha.practice.commands.SpawnCommand(this);
        getCommand("spawn").setExecutor(spawnCmd);
        
        com.moha.practice.commands.SetSpawnCommand setSpawnCmd = new com.moha.practice.commands.SetSpawnCommand(this);
        getCommand("setspawn").setExecutor(setSpawnCmd);
        getCommand("leave").setExecutor(new com.moha.practice.commands.LeaveCommand(this));

        startConfigWatcher();

        getLogger().info("Moha Practice Plugin V1 has been enabled!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("Moha Practice Plugin V1 has been disabled!");
    }

    public static PracticePlugin getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public PlayerManager getPlayerManager() { return playerManager; }
    public KitManager getKitManager() { return kitManager; }
    public ArenaManager getArenaManager() { return arenaManager; }
    public MatchManager getMatchManager() { return matchManager; }
    public QueueManager getQueueManager() { return queueManager; }
    public EloManager getEloManager() { return eloManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public DuelManager getDuelManager() { return duelManager; }
    public SpectatorManager getSpectatorManager() { return spectatorManager; }
    public com.moha.practice.managers.MessageManager getMessageManager() { return messageManager; }
    
    public org.bukkit.configuration.file.FileConfiguration getGamesConfig() { return gamesConfig; }
    public org.bukkit.configuration.file.FileConfiguration getArenasConfig() { return arenasConfig; }
    public org.bukkit.configuration.file.FileConfiguration getScoreboardsConfig() { return scoreboardsConfig; }
    public org.bukkit.configuration.file.FileConfiguration getHotbarConfig() { return hotbarConfig; }
    public org.bukkit.configuration.file.FileConfiguration getItemsConfig() { return itemsConfig; }

    private void loadGamesConfig() {
        File gamesFile = new File(getDataFolder(), "games.yml");
        if (!gamesFile.exists()) {
            saveResource("games.yml", false);
        }
        gamesConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(gamesFile);
        
        arenasFile = new File(getDataFolder(), "arenas.yml");
        if (!arenasFile.exists()) {
            try {
                arenasFile.createNewFile();
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }
        arenasConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(arenasFile);

        File scoreboardsFile = new File(getDataFolder(), "scoreboards.yml");
        if (!scoreboardsFile.exists()) {
            saveResource("scoreboards.yml", false);
        }
        scoreboardsConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(scoreboardsFile);

        File hotbarFile = new File(getDataFolder(), "hotbar.yml");
        if (!hotbarFile.exists()) {
            saveResource("hotbar.yml", false);
        }
        hotbarConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(hotbarFile);

        File itemsFile = new File(getDataFolder(), "items.yml");
        if (!itemsFile.exists()) {
            saveResource("items.yml", false);
        }
        itemsConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(itemsFile);
    }
    
    private void startConfigWatcher() {
        new org.bukkit.scheduler.BukkitRunnable() {
            private final java.io.File configFile = new java.io.File(getDataFolder(), "config.yml");
            private final java.io.File messagesFile = new java.io.File(getDataFolder(), "messages.yml");
            private final java.io.File hotbarFile = new java.io.File(getDataFolder(), "hotbar.yml");
            private final java.io.File gamesFile = new java.io.File(getDataFolder(), "games.yml");
            private final java.io.File scoreboardsFile = new java.io.File(getDataFolder(), "scoreboards.yml");
            private final java.io.File itemsFile = new java.io.File(getDataFolder(), "items.yml");

            private long lastConfig = configFile.exists() ? configFile.lastModified() : 0;
            private long lastMessages = messagesFile.exists() ? messagesFile.lastModified() : 0;
            private long lastHotbar = hotbarFile.exists() ? hotbarFile.lastModified() : 0;
            private long lastGames = gamesFile.exists() ? gamesFile.lastModified() : 0;
            private long lastScoreboards = scoreboardsFile.exists() ? scoreboardsFile.lastModified() : 0;
            private long lastItems = itemsFile.exists() ? itemsFile.lastModified() : 0;

            @Override
            public void run() {
                if (configFile.exists() && configFile.lastModified() > lastConfig) {
                    reloadConfig();
                    lastConfig = configFile.lastModified();
                    getLogger().info("Auto-reloaded config.yml");
                }
                if (messagesFile.exists() && messagesFile.lastModified() > lastMessages) {
                    if (messageManager != null) messageManager.loadMessages();
                    lastMessages = messagesFile.lastModified();
                    getLogger().info("Auto-reloaded messages.yml");
                }
                if (hotbarFile.exists() && hotbarFile.lastModified() > lastHotbar) {
                    hotbarConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(hotbarFile);
                    lastHotbar = hotbarFile.lastModified();
                    getLogger().info("Auto-reloaded hotbar.yml");
                }
                if (gamesFile.exists() && gamesFile.lastModified() > lastGames) {
                    gamesConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(gamesFile);
                    lastGames = gamesFile.lastModified();
                    getLogger().info("Auto-reloaded games.yml");
                }
                if (scoreboardsFile.exists() && scoreboardsFile.lastModified() > lastScoreboards) {
                    scoreboardsConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(scoreboardsFile);
                    lastScoreboards = scoreboardsFile.lastModified();
                    getLogger().info("Auto-reloaded scoreboards.yml");
                }
                if (itemsFile.exists() && itemsFile.lastModified() > lastItems) {
                    itemsConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(itemsFile);
                    lastItems = itemsFile.lastModified();
                    getLogger().info("Auto-reloaded items.yml");
                }
            }
        }.runTaskTimer(this, 100L, 100L); // Check every 5 seconds synchronously
    }

    public void saveArenasConfig() {
        try {
            arenasConfig.save(arenasFile);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    public org.bukkit.Location getSpawnLocation() {
        String worldName = getConfig().getString("spawn.world", "world");
        org.bukkit.World world = org.bukkit.Bukkit.getWorld(worldName);
        if (world == null) {
            world = org.bukkit.Bukkit.getWorlds().get(0);
        }
        double x = getConfig().getDouble("spawn.x", 0.5);
        double y = getConfig().getDouble("spawn.y", 100.0);
        double z = getConfig().getDouble("spawn.z", 0.5);
        float yaw = (float) getConfig().getDouble("spawn.yaw", 0.0);
        float pitch = (float) getConfig().getDouble("spawn.pitch", 0.0);
        return new org.bukkit.Location(world, x, y, z, yaw, pitch);
    }
}
