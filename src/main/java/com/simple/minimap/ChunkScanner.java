package com.simple.minimap;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class ChunkScanner {
    private static int tickCounter = 0;

    public static void tick() {
        tickCounter++;
        if (tickCounter < 20) return;
        tickCounter = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        int radius = 50;
        int playerY = playerPos.getY();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;

                BlockPos topPos = null;
                BlockState topState = null;

                for (int dy = 200; dy >= -100; dy--) {
                    BlockPos checkPos = new BlockPos(playerPos.getX() + dx, playerY + dy, playerPos.getZ() + dz);
                    BlockState state = client.world.getBlockState(checkPos);
                    if (!state.isAir()) {
                        topPos = checkPos;
                        topState = state;
                        break;
                    }
                }

                if (topPos == null || topState == null) continue;
                if (MapDataStorage.getBlockColor(topPos.getX(), topPos.getY(), topPos.getZ()) != null) continue;

                int color;

                // Ручные цвета для проблемных блоков
                if (topState.getBlock() == Blocks.NETHER_PORTAL) {
                    color = 0xFF800080;
                } else if (topState.getBlock() == Blocks.RED_SAND) {
                    color = 0xFFD87F33;
                } else if (topState.getBlock() == Blocks.SANDSTONE || 
                           topState.getBlock() == Blocks.CUT_SANDSTONE || 
                           topState.getBlock() == Blocks.CHISELED_SANDSTONE || 
                           topState.getBlock() == Blocks.SMOOTH_SANDSTONE) {
                    color = 0xFFE6D8A0;
                } else if (topState.getBlock() == Blocks.TERRACOTTA || 
                           topState.getBlock() == Blocks.WHITE_TERRACOTTA || 
                           topState.getBlock() == Blocks.ORANGE_TERRACOTTA || 
                           topState.getBlock() == Blocks.MAGENTA_TERRACOTTA || 
                           topState.getBlock() == Blocks.LIGHT_BLUE_TERRACOTTA || 
                           topState.getBlock() == Blocks.YELLOW_TERRACOTTA || 
                           topState.getBlock() == Blocks.LIME_TERRACOTTA || 
                           topState.getBlock() == Blocks.PINK_TERRACOTTA || 
                           topState.getBlock() == Blocks.GRAY_TERRACOTTA || 
                           topState.getBlock() == Blocks.LIGHT_GRAY_TERRACOTTA || 
                           topState.getBlock() == Blocks.CYAN_TERRACOTTA || 
                           topState.getBlock() == Blocks.PURPLE_TERRACOTTA || 
                           topState.getBlock() == Blocks.BLUE_TERRACOTTA || 
                           topState.getBlock() == Blocks.BROWN_TERRACOTTA || 
                           topState.getBlock() == Blocks.GREEN_TERRACOTTA || 
                           topState.getBlock() == Blocks.RED_TERRACOTTA || 
                           topState.getBlock() == Blocks.BLACK_TERRACOTTA) {
                    color = 0xFF9E5B44;
                } else if (topState.getBlock() == Blocks.OBSIDIAN) {
                    color = 0xFF1A0D2B;
                } else if (topState.getBlock() == Blocks.ICE || 
                           topState.getBlock() == Blocks.BLUE_ICE || 
                           topState.getBlock() == Blocks.FROSTED_ICE) {
                    color = 0xFF9AC2E6;
                } else if (topState.getBlock() == Blocks.SNOW || 
                           topState.getBlock() == Blocks.SNOW_BLOCK) {
                    color = 0xFFF0F0F0;
                } else if (topState.getBlock() == Blocks.CLAY) {
                    color = 0xFF9EA7B8;
                } else if (topState.getBlock() == Blocks.NETHERRACK) {
                    color = 0xFF7A2E2E;
                } else if (topState.getBlock() == Blocks.SOUL_SAND) {
                    color = 0xFF5A3F2E;
                } else if (topState.getBlock() == Blocks.GLOWSTONE) {
                    color = 0xFFFFD966;
                } else if (topState.getBlock() == Blocks.NETHER_QUARTZ_ORE) {
                    color = 0xFFF0E6D2;
                } else if (topState.getBlock() == Blocks.MAGMA_BLOCK) {
                    color = 0xFF8B3A1C;
                } else if (topState.getBlock() == Blocks.LAVA) {
                    color = 0xFFFF6600;
                } else if (topState.getBlock() == Blocks.WATER) {
                    color = 0xFF3F76E4;
                } else {
                    color = topState.getMaterial().getColor().color;

                    if (topState.getBlock() == Blocks.GRASS_BLOCK ||
                        topState.getBlock() == Blocks.GRASS ||
                        topState.getBlock() == Blocks.TALL_GRASS ||
                        topState.getBlock() == Blocks.FERN ||
                        topState.getBlock() == Blocks.OAK_LEAVES) {

                        int biomeColor = client.getBlockColors().getColor(topState, client.world, topPos, 0);
                        if (biomeColor != -1) {
                            color = biomeColor;
                        }
                    }
                }

                color = 0xFF000000 | color;
                MapDataStorage.setBlockColor(topPos.getX(), topPos.getY(), topPos.getZ(), color);
            }
        }
    }
}
