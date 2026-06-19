package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.models.ArenaInstance;
import com.moha.practice.models.ArenaTemplate;
import com.moha.practice.utils.SchematicUtil;
import com.moha.practice.utils.VoidGenerator;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ArenaManager {

    private final PracticePlugin plugin;
    private final Map<String, ArenaTemplate> templates;
    private final List<ArenaInstance> instances;

    public ArenaManager(PracticePlugin plugin) {
        this.plugin = plugin;
        this.templates = new ConcurrentHashMap<>();
        this.instances = new ArrayList<>();
        loadArenas();
    }

    private void loadArenas() {
        FileConfiguration config = plugin.getArenasConfig();
        if (!config.contains("arenas")) return;

        ConfigurationSection arenasSection = config.getConfigurationSection("arenas");
        for (String name : arenasSection.getKeys(false)) {
            ConfigurationSection section = arenasSection.getConfigurationSection(name);
            
            KitType type = KitType.valueOf(section.getString("type"));
            ArenaTemplate template = new ArenaTemplate(name, type);
            template.setEnabled(section.getBoolean("enabled", false));

            String worldName = section.getString("world");
            if (worldName != null) {
                World world = Bukkit.getWorld(worldName);
                if (world == null) {
                    WorldCreator wc = new WorldCreator(worldName);
                    wc.generator(new VoidGenerator());
                    world = Bukkit.createWorld(wc);
                }

                template.setSpawn1(loadLocation(section, "spawn1", world));
                template.setSpawn2(loadLocation(section, "spawn2", world));
                template.setBed1(loadLocation(section, "bed1", world));
                template.setBed2(loadLocation(section, "bed2", world));
                template.setPos1(loadLocation(section, "pos1", world));
                template.setPos2(loadLocation(section, "pos2", world));

                templates.put(name.toLowerCase(), template);

                if (template.isSetup()) {
                    template.setSchematic(SchematicUtil.capture(template.getPos1(), template.getPos2()));
                    generateInstances(template);
                }
            }
        }
    }

    private Location loadLocation(ConfigurationSection section, String key, World world) {
        if (!section.contains(key)) return null;
        ConfigurationSection locSec = section.getConfigurationSection(key);
        double x = locSec.getDouble("x");
        double y = locSec.getDouble("y");
        double z = locSec.getDouble("z");
        float yaw = (float) locSec.getDouble("yaw", 0);
        float pitch = (float) locSec.getDouble("pitch", 0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    private void generateInstances(ArenaTemplate template) {
        int copies = plugin.getConfig().getInt("arenas.instances-per-template", 50);
        World world = template.getSpawn1().getWorld();
        
        int minX = Math.min(template.getPos1().getBlockX(), template.getPos2().getBlockX());
        int minY = Math.min(template.getPos1().getBlockY(), template.getPos2().getBlockY());
        int minZ = Math.min(template.getPos1().getBlockZ(), template.getPos2().getBlockZ());
        
        for (int i = 1; i <= copies; i++) {
            Location baseTarget = new Location(world, minX, minY, minZ + (i * 10000));
            SchematicUtil.paste(template.getSchematic(), baseTarget);
            
            ArenaInstance instance = new ArenaInstance(template, i, baseTarget);
            instances.add(instance);
        }
        plugin.getLogger().info("Generated " + copies + " instances for arena " + template.getName());
    }

    public void saveTemplate(ArenaTemplate template) {
        FileConfiguration config = plugin.getArenasConfig();
        String path = "arenas." + template.getName() + ".";
        
        config.set(path + "type", template.getType().name());
        config.set(path + "enabled", template.isEnabled());
        config.set(path + "world", "world_" + template.getName());
        
        saveLocation(config, path + "spawn1", template.getSpawn1());
        saveLocation(config, path + "spawn2", template.getSpawn2());
        saveLocation(config, path + "bed1", template.getBed1());
        saveLocation(config, path + "bed2", template.getBed2());
        saveLocation(config, path + "pos1", template.getPos1());
        saveLocation(config, path + "pos2", template.getPos2());

        plugin.saveArenasConfig();
    }

    private void saveLocation(FileConfiguration config, String path, Location loc) {
        if (loc == null) {
            config.set(path, null);
            return;
        }
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
    }

    public void deleteTemplate(String name) {
        templates.remove(name.toLowerCase());
        instances.removeIf(i -> i.getTemplate().getName().equalsIgnoreCase(name));
        
        plugin.getArenasConfig().set("arenas." + name, null);
        plugin.saveArenasConfig();
    }

    public ArenaTemplate createArenaWorld(String name, KitType type) {
        if (templates.containsKey(name.toLowerCase())) {
            return null;
        }
        
        WorldCreator wc = new WorldCreator("world_" + name);
        wc.generator(new VoidGenerator());
        World world = Bukkit.createWorld(wc);
        
        world.getBlockAt(0, 100, 0).setType(org.bukkit.Material.BEDROCK);

        ArenaTemplate template = new ArenaTemplate(name, type);
        templates.put(name.toLowerCase(), template);
        saveTemplate(template);
        return template;
    }

    public ArenaTemplate getTemplate(String name) {
        return templates.get(name.toLowerCase());
    }
    
    public ArenaTemplate getTemplateAt(Location loc) {
        for (ArenaTemplate template : templates.values()) {
            if (template.getPos1() == null || template.getPos2() == null) continue;
            if (!loc.getWorld().equals(template.getPos1().getWorld())) continue;

            double x1 = Math.min(template.getPos1().getX(), template.getPos2().getX());
            double y1 = Math.min(template.getPos1().getY(), template.getPos2().getY());
            double z1 = Math.min(template.getPos1().getZ(), template.getPos2().getZ());

            double x2 = Math.max(template.getPos1().getX(), template.getPos2().getX());
            double y2 = Math.max(template.getPos1().getY(), template.getPos2().getY());
            double z2 = Math.max(template.getPos1().getZ(), template.getPos2().getZ());

            if (loc.getX() >= x1 && loc.getX() <= x2 && loc.getY() >= y1 && loc.getY() <= y2 && loc.getZ() >= z1 && loc.getZ() <= z2) {
                return template;
            }
        }
        return null;
    }

    public List<ArenaTemplate> getTemplates() {
        return new ArrayList<>(templates.values());
    }

    public ArenaInstance getFirstFreeInstance(KitType type) {
        for (ArenaInstance instance : instances) {
            if (instance.getTemplate().getType() == type && instance.getTemplate().isEnabled() && !instance.isInUse()) {
                return instance;
            }
        }
        return null;
    }
    
    public void compileAndInstantiate(ArenaTemplate template) {
        if (!template.isSetup()) return;
        template.setSchematic(SchematicUtil.capture(template.getPos1(), template.getPos2()));
        
        instances.removeIf(i -> i.getTemplate().getName().equalsIgnoreCase(template.getName()));
        
        generateInstances(template);
        saveTemplate(template);
    }
}
