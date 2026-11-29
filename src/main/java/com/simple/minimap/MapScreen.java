package com.simple.minimap;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.BlockPos;

import java.util.Map;

public class MapScreen extends Screen {
    private final int radius = 64; // Сколько блоков вокруг игрока показывать

    public MapScreen() {
        super(new LiteralText("World Map"));
    }

    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f matrix = matrices.peek().getModel();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, VertexFormats.POSITION_COLOR);

        BlockPos playerPos = client.player.getBlockPos();
        int playerX = playerPos.getX();
        int playerY = playerPos.getY();
        int playerZ = playerPos.getZ();

        // Перебираем все сохранённые блоки
        for (Map.Entry<Long, Integer> entry : MapDataStorage.getAllBlocks().entrySet()) {
            long key = entry.getKey();
            int color = entry.getValue();

            // Распаковываем координаты (должно совпадать с pack в MapDataStorage)
            int x = (int) (key >> 38);
            int y = (int) ((key >> 26) & 0xFFF);
            int z = (int) (key & 0x3FFFFFF);

            // Оставляем только блоки в радиусе от игрока (для производительности)
            if (Math.abs(x - playerX) > radius || Math.abs(z - playerZ) > radius) continue;
            if (Math.abs(y - playerY) > 10) continue; // Чтобы не рисовать подземные и небесные слои

            // Вычисляем экранные координаты
            int screenX = centerX + (x - playerX);
            int screenY = centerY + (z - playerZ);

            // Рисуем пиксель
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = ((color >> 24) & 0xFF) / 255f;

            buffer.vertex(matrix, screenX, screenY + 1, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + 1, screenY + 1, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + 1, screenY, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX, screenY, 0).color(r, g, b, a).next();
        }

        tessellator.draw();

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();

        // Рисуем маркер игрока (красная точка)
        fill(matrices, centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFF0000);

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false; // Игра не должна ставиться на паузу, пока карта открыта
    }
}
