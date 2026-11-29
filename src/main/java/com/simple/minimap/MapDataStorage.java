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

    // Для рендера всей карты
    public static Map<Long, Integer> getAllBlocks() {
        return blocks;
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (z & 0x3FFFFFF);
    }
}