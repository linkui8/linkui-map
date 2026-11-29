package com.simple.minimap;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class ChunkScanner {
    private static int tickCounter = 0;

    public static void tick() {
        tickCounter++;
        if (tickCounter < 10) return; // Сканируем чаще (раз в 0.5 сек), чтобы не пропускать движение
        tickCounter = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        int radius = 30;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -5; y <= 5; y++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (playerPos.getSquaredDistance(pos) > radius * radius) continue;

                    // Проверяем, есть ли уже этот блок в памяти
                    if (MapDataStorage.getBlockColor(pos.getX(), pos.getY(), pos.getZ()) != null) continue;

                    BlockState state = client.world.getBlockState(pos);
                    if (state.isAir()) continue;

                    int color = state.getBlock().getDefaultState().getMapColor(client.world, pos).color;
                    color = 0xFF000000 | color;
                    MapDataStorage.setBlockColor(pos.getX(), pos.getY(), pos.getZ(), color);
                }
            }
        }
    }
}
