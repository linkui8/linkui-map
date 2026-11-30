package com.simple.minimap;

import java.util.HashMap;
import java.util.Map;

public class MapDataStorage {
    private static final Map<Long, Integer> blocks = new HashMap<>();

    public static void setBlockColor(int x, int y, int z, int color) {
        blocks.put(pack(x, y, z), color);
    }

    public static Integer getBlockColor(int x, int y, int z) {
        return blocks.get(pack(x, y, z));
    }

    public static Map<Long, Integer> getAllBlocks() {
        return blocks;
    }

    public static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (z & 0x3FFFFFF);
    }

    public static int unpackX(long packed) {
        int x = (int) (packed >> 38);
        if (x >= (1 << 25)) x -= (1 << 26);
        return x;
    }

    public static int unpackY(long packed) {
        return (int) ((packed >> 26) & 0xFFF);
    }

    public static int unpackZ(long packed) {
        int z = (int) (packed & 0x3FFFFFF);
        if (z >= (1 << 25)) z -= (1 << 26);
        return z;
    }
}
