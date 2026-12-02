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
        int radius = 30;
        int playerY = playerPos.getY();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                // Проверка расстояния (круг)
                if (dx * dx + dz * dz > radius * radius) continue;

                // Ищем верхний блок в этой колонке.
                // Начинаем с высоты playerY + 20 (чтобы видеть холмы) и идём вниз до playerY - 20.
                BlockPos topPos = null;
                BlockState topState = null;

                for (int dy = 100; dy >= -30; dy--) {
                    BlockPos checkPos = new BlockPos(playerPos.getX() + dx, playerY + dy, playerPos.getZ() + dz);
                    BlockState state = client.world.getBlockState(checkPos);
                    if (!state.isAir()) {
                        topPos = checkPos;
                        topState = state;
                        break;
                    }
                }

                if (topPos == null || topState == null) continue;

                // Если блок уже сохранён — пропускаем
                if (MapDataStorage.getBlockColor(topPos.getX(), topPos.getY(), topPos.getZ()) != null) continue;

                // Получаем цвет
                int color = topState.getMaterial().getColor().color;

                // Для травы и листвы берём цвет биома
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

                color = 0xFF000000 | color;
                MapDataStorage.setBlockColor(topPos.getX(), topPos.getY(), topPos.getZ(), color);
            }
        }
    }
}
