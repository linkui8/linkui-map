package com.simple.minimap;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

public class MapScreen extends Screen {
    private final int radius = 64;
    private int cameraX;
    private int cameraZ;
    private boolean isDragging = false;
    private double lastMouseX, lastMouseY;
    private boolean initialized = false;

    public MapScreen() {
        super(new LiteralText("World Map"));
    }

    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        // Инициализация камеры при первом открытии
        if (!initialized) {
            cameraX = client.player.getBlockX();
            cameraZ = client.player.getBlockZ();
            initialized = true;
        }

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

        for (Map.Entry<Long, Integer> entry : MapDataStorage.getAllBlocks().entrySet()) {
            long key = entry.getKey();
            int color = entry.getValue();

            int x = MapDataStorage.unpackX(key);
            int y = MapDataStorage.unpackY(key);
            int z = MapDataStorage.unpackZ(key);

            // Оставляем только блоки в радиусе от КАМЕРЫ (а не от игрока)
            if (Math.abs(x - cameraX) > radius || Math.abs(z - cameraZ) > radius) continue;
            if (Math.abs(y - playerY) > 10) continue;

            // Рисуем относительно камеры
            int screenX = centerX + (x - cameraX);
            int screenY = centerY + (z - cameraZ);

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

        // Маркер игрока (красная точка) относительно камеры
        int playerScreenX = centerX + (playerX - cameraX);
        int playerScreenY = centerY + (playerZ - cameraZ);
        fill(matrices, playerScreenX - 2, playerScreenY - 2, playerScreenX + 2, playerScreenY + 2, 0xFFFF0000);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // Левая кнопка мыши
            isDragging = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isDragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDragging) {
            cameraX -= (int) deltaX;
            cameraZ -= (int) deltaY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (keyCode == GLFW.GLFW_KEY_M) {
            client.setScreen(null); // Закрыть карту по M
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_R) {
            // Вернуться к игроку
            if (client.player != null) {
                cameraX = client.player.getBlockX();
                cameraZ = client.player.getBlockZ();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean shouldPause() {
        return false;
    }
}
