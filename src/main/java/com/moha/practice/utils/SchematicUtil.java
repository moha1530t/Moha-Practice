package com.moha.practice.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

public class SchematicUtil {

    public static class StoredBlock {
        public final int dx, dy, dz;
        public final Material material;
        public final byte data;

        public StoredBlock(int dx, int dy, int dz, Material material, byte data) {
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
            this.material = material;
            this.data = data;
        }
    }

    public static class Schematic {
        private final List<StoredBlock> blocks;
        
        public Schematic() {
            this.blocks = new ArrayList<>();
        }

        public void addBlock(int dx, int dy, int dz, Material mat, byte data) {
            blocks.add(new StoredBlock(dx, dy, dz, mat, data));
        }

        public List<StoredBlock> getBlocks() {
            return blocks;
        }
    }

    public static Schematic capture(Location pos1, Location pos2) {
        Schematic schematic = new Schematic();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());

        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        org.bukkit.World world = pos1.getWorld();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (block.getType() != Material.AIR) {
                        schematic.addBlock(x - minX, y - minY, z - minZ, block.getType(), block.getData());
                    }
                }
            }
        }
        return schematic;
    }

    public static void paste(Schematic schematic, Location targetMinLoc) {
        org.bukkit.World world = targetMinLoc.getWorld();
        int baseX = targetMinLoc.getBlockX();
        int baseY = targetMinLoc.getBlockY();
        int baseZ = targetMinLoc.getBlockZ();

        for (StoredBlock sb : schematic.getBlocks()) {
            Block block = world.getBlockAt(baseX + sb.dx, baseY + sb.dy, baseZ + sb.dz);
            block.setType(sb.material);
            block.setData(sb.data);
        }
    }
}
