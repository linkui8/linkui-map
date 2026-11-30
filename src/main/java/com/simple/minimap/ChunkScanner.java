package com.simple.minimap;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.BlockPos;

public class ChunkScanner {
    private static int tickCounter = 0;

    public static void tick() {
        tickCounter++;
        if (tickCounter < 10) return; // Раз в 0.5 секунды
        tickCounter = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        int radius = 30;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -5; dy <= 5; dy++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);

                    // Проверка расстояния (круг, а не куб)
                    if (playerPos.getSquaredDistance(pos) > radius * radius) continue;

                    // Если блок уже сохранён — пропускаем
                    if (MapDataStorage.getBlockColor(pos.getX(), pos.getY(), pos.getZ()) != null) continue;

                    BlockState state = client.world.getBlockState(pos);
                    if (state.isAir()) continue;

                    // Пытаемся получить цвет из спрайта блока (как в Distant Horizons)
                    int color;
                    try {
                        BakedModel model = client.getBlockRenderManager().getModel(state);
                        Sprite sprite = model.getSprite();
                        // Упрощённый способ: берём цвет из центра спрайта
                        // В реальном DH усредняют все пиксели, но для старта сойдёт
                        int spriteColor = sprite.getColor(8, 8); // Пиксель в центре
                        color = 0xFF000000 | spriteColor;
                    } catch (Exception e) {
                        // Если не получилось — фоллбэк на MapColor
                        color = 0xFF000000 | state.getMaterial().getColor().color;
                    }

                    MapDataStorage.setBlockColor(pos.getX(), pos.getY(), pos.getZ(), color);
                }
            }
        }
    }
}
