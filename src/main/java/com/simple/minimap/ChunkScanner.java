package com.simple.minimap;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class ChunkScanner {
    private static int tickCounter = 0;

    public static void tick() {
        tickCounter++;
        if (tickCounter < 10) return;
        tickCounter = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        int radius = 30;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -5; dy <= 5; dy++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);
                    if (playerPos.getSquaredDistance(pos) > radius * radius) continue;
                    if (MapDataStorage.getBlockColor(pos.getX(), pos.getY(), pos.getZ()) != null) continue;

                    BlockState state = client.world.getBlockState(pos);
                    if (state.isAir()) continue;

                    int color = state.getMaterial().getColor().color;

                    if (state.getBlock() == Blocks.GRASS_BLOCK || 
                        state.getBlock() == Blocks.GRASS || 
                        state.getBlock() == Blocks.TALL_GRASS ||
                        state.getBlock() == Blocks.FERN ||
                        state.getBlock() == Blocks.OAK_LEAVES) {
                        
                        int biomeColor = client.getBlockColors().getColor(state, client.world, pos, 0);
                        if (biomeColor != -1) {
                            color = biomeColor;
                        }
                    }
                    
                    color = 0xFF000000 | color;
                    MapDataStorage.setBlockColor(pos.getX(), pos.getY(), pos.getZ(), color);
                }
            }
        }
    }
}
