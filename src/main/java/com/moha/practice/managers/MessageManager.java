package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class MessageManager {

    private final PracticePlugin plugin;
    private FileConfiguration messagesConfig;
    private File messagesFile;

    public MessageManager(PracticePlugin plugin) {
        this.plugin = plugin;
        loadMessages();
    }

    public void loadMessages() {
        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public String getMessage(String path) {
        String message = messagesConfig.getString("messages." + path);
        if (message == null) {
            return ChatColor.RED + "Missing message: " + path;
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public String getMessageWithPrefix(String path) {
        String prefix = messagesConfig.getString("messages.prefix", "");
        return ChatColor.translateAlternateColorCodes('&', prefix) + getMessage(path);
    }
}
