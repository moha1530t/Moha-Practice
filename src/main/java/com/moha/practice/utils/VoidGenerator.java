package com.moha.practice.utils;

import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

public class VoidGenerator extends ChunkGenerator {

    @Override
    public byte[] generate(World world, Random random, int x, int z) {
        return new byte[65536]; // Returns an entirely empty chunk
    }

    @Override
    public boolean canSpawn(World world, int x, int z) {
        return true;
    }
}
