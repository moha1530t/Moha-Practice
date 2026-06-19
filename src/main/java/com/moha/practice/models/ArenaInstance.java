package com.moha.practice.models;

import org.bukkit.Location;

public class ArenaInstance {

    private final ArenaTemplate template;
    private final int id;
    private final Location baseLocation;
    
    private final Location spawn1;
    private final Location spawn2;
    private final Location bed1;
    private final Location bed2;
    
    private final Location pos1;
    private final Location pos2;
    
    private boolean inUse;

    public ArenaInstance(ArenaTemplate template, int id, Location baseLocation) {
        this.template = template;
        this.id = id;
        this.baseLocation = baseLocation;
        this.inUse = false;

        Location min = getMinPos(template.getPos1(), template.getPos2());

        this.spawn1 = calculateRelative(template.getSpawn1(), min, baseLocation);
        this.spawn2 = calculateRelative(template.getSpawn2(), min, baseLocation);
        
        this.pos1 = calculateRelative(template.getPos1(), min, baseLocation);
        this.pos2 = calculateRelative(template.getPos2(), min, baseLocation);
        
        if (template.getBed1() != null) {
            this.bed1 = calculateRelative(template.getBed1(), min, baseLocation);
        } else this.bed1 = null;
        
        if (template.getBed2() != null) {
            this.bed2 = calculateRelative(template.getBed2(), min, baseLocation);
        } else this.bed2 = null;
    }

    private Location getMinPos(Location p1, Location p2) {
        return new Location(p1.getWorld(), Math.min(p1.getBlockX(), p2.getBlockX()), Math.min(p1.getBlockY(), p2.getBlockY()), Math.min(p1.getBlockZ(), p2.getBlockZ()));
    }

    private Location calculateRelative(Location loc, Location minPos, Location newBase) {
        double dx = loc.getX() - minPos.getBlockX();
        double dy = loc.getY() - minPos.getBlockY();
        double dz = loc.getZ() - minPos.getBlockZ();
        
        return new Location(newBase.getWorld(), newBase.getX() + dx, newBase.getY() + dy, newBase.getZ() + dz, loc.getYaw(), loc.getPitch());
    }

    public ArenaTemplate getTemplate() { return template; }
    public int getId() { return id; }
    public Location getBaseLocation() { return baseLocation; }
    
    public Location getSpawn1() { return spawn1; }
    public Location getSpawn2() { return spawn2; }
    public Location getBed1() { return bed1; }
    public Location getBed2() { return bed2; }
    
    public Location getPos1() { return pos1; }
    public Location getPos2() { return pos2; }

    public boolean isInUse() { return inUse; }
    public void setInUse(boolean inUse) { this.inUse = inUse; }
}
