package com.simple.minimap;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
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

                    int color = getAverageColor(client, state);
                    MapDataStorage.setBlockColor(pos.getX(), pos.getY(), pos.getZ(), color);
                }
            }
        }
    }

    private static int getAverageColor(MinecraftClient client, BlockState state) {
        try {
            BakedModel model = client.getBlockRenderManager().getModel(state);
            Sprite sprite = model.getSprite();
            
            // В 1.16.5 поле images хранит NativeImage[] (обычно один элемент)
            NativeImage image = sprite.images[0];
            
            int width = image.getWidth();
            int height = image.getHeight();
            
            long r = 0, g = 0, b = 0;
            int count = 0;

            // Усредняем весь спрайт целиком
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int pixel = image.getPixelColor(x, y);
                    int alpha = (pixel >> 24) & 0xFF;
                    if (alpha < 128) continue; // Игнорируем прозрачные пиксели
                    
                    r += (pixel >> 16) & 0xFF;
                    g += (pixel >> 8) & 0xFF;
                    b += pixel & 0xFF;
                    count++;
                }
            }

            if (count == 0) return 0xFFFFFFFF;
            
            int avgR = (int) (r / count);
            int avgG = (int) (g / count);
            int avgB = (int) (b / count);
            
            return 0xFF000000 | (avgR << 16) | (avgG << 8) | avgB;
        } catch (Exception e) {
            // Запасной вариант, если текстура недоступна
            return 0xFF000000 | state.getMaterial().getColor().color;
        }
    }
}
