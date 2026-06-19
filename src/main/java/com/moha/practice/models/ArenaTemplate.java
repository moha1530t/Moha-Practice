package com.moha.practice.models;

import com.moha.practice.enums.KitType;
import com.moha.practice.utils.SchematicUtil;
import org.bukkit.Location;

public class ArenaTemplate {

    private String name;
    private KitType type;
    private boolean enabled;

    private Location spawn1;
    private Location spawn2;

    private Location bed1;
    private Location bed2;

    private Location pos1;
    private Location pos2;

    private SchematicUtil.Schematic schematic;

    public ArenaTemplate(String name, KitType type) {
        this.name = name;
        this.type = type;
        this.enabled = false;
    }

    public String getName() { return name; }
    public KitType getType() { return type; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Location getSpawn1() { return spawn1; }
    public void setSpawn1(Location spawn1) { this.spawn1 = spawn1; }

    public Location getSpawn2() { return spawn2; }
    public void setSpawn2(Location spawn2) { this.spawn2 = spawn2; }

    public Location getBed1() { return bed1; }
    public void setBed1(Location bed1) { this.bed1 = bed1; }

    public Location getBed2() { return bed2; }
    public void setBed2(Location bed2) { this.bed2 = bed2; }

    public Location getPos1() { return pos1; }
    public void setPos1(Location pos1) { this.pos1 = pos1; }

    public Location getPos2() { return pos2; }
    public void setPos2(Location pos2) { this.pos2 = pos2; }

    public SchematicUtil.Schematic getSchematic() { return schematic; }
    public void setSchematic(SchematicUtil.Schematic schematic) { this.schematic = schematic; }

    public boolean isSetup() {
        if (spawn1 == null || spawn2 == null) return false;
        if (pos1 == null || pos2 == null) return false;
        
        if (type == KitType.BEDFIGHT || type == KitType.FIREBALL_FIGHT) {
            if (bed1 == null || bed2 == null) return false;
        }
        return true;
    }
}
