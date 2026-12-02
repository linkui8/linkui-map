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
        int radius = 45;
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

                // Перекрашиваем песчаник (все виды) в песочный цвет
                if (topState.getBlock() == Blocks.SANDSTONE || 
                    topState.getBlock() == Blocks.CUT_SANDSTONE || 
                    topState.getBlock() == Blocks.CHISELED_SANDSTONE || 
                    topState.getBlock() == Blocks.SMOOTH_SANDSTONE) {
                    color = 0xFFE6D8A0;
                } else if (topState.getBlock() == Blocks.RED_SANDSTONE || 
                           topState.getBlock() == Blocks.CUT_RED_SANDSTONE || 
                           topState.getBlock() == Blocks.CHISELED_RED_SANDSTONE || 
                           topState.getBlock() == Blocks.SMOOTH_RED_SANDSTONE) {
                    color = 0xFFD87F33;
                } else {
                    // Всё остальное — как в игре (MapColor)
                    color = topState.getMaterial().getColor().color;

                    // Трава и листва — цвет биома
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
