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
    private int cameraX;
    private int cameraZ;
    private boolean isDragging = false;
    private boolean initialized = false;
    private final int margin = 20;
    private int zoomLevel = 1; // 1 = обычный масштаб, 2 = x2, 3 = x3 и т.д.

    public MapScreen() {
        super(new LiteralText("World Map"));
    }

    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        if (!initialized) {
            cameraX = client.player.getBlockPos().getX();
            cameraZ = client.player.getBlockPos().getZ();
            initialized = true;
        }

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int mapLeft = margin;
        int mapTop = margin;
        int mapRight = this.width - margin;
        int mapBottom = this.height - margin;

        // Фон (туман войны)
        fill(matrices, mapLeft, mapTop, mapRight, mapBottom, 0xFF1A1A1A);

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

            if (Math.abs(y - playerY) > 10) continue;

            // Применяем зум: координаты умножаются на zoomLevel
            int screenX = centerX + (x - cameraX) * zoomLevel;
            int screenY = centerY + (z - cameraZ) * zoomLevel;

            if (screenX < mapLeft || screenX > mapRight || screenY < mapTop || screenY > mapBottom) continue;

            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = ((color >> 24) & 0xFF) / 255f;

            // Рисуем квадрат размером с zoomLevel (чтобы при увеличении блоки не были точками)
            buffer.vertex(matrix, screenX, screenY + zoomLevel, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + zoomLevel, screenY + zoomLevel, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + zoomLevel, screenY, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX, screenY, 0).color(r, g, b, a).next();
        }

        tessellator.draw();

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();

        // Маркер игрока
        int playerScreenX = centerX + (playerX - cameraX) * zoomLevel;
        int playerScreenY = centerY + (playerZ - cameraZ) * zoomLevel;
        if (playerScreenX >= mapLeft && playerScreenX <= mapRight && playerScreenY >= mapTop && playerScreenY <= mapBottom) {
            fill(matrices, playerScreenX - 2, playerScreenY - 2, playerScreenX + 2, playerScreenY + 2, 0xFFFF0000);
        }

        // Рамка карты
        int borderColor = 0xFFAAAAAA;
        fill(matrices, mapLeft - 2, mapTop - 2, mapRight + 2, mapTop, borderColor);
        fill(matrices, mapLeft - 2, mapBottom, mapRight + 2, mapBottom + 2, borderColor);
        fill(matrices, mapLeft - 2, mapTop, mapLeft, mapBottom, borderColor);
        fill(matrices, mapRight, mapTop, mapRight + 2, mapBottom, borderColor);

        // Координаты под курсором
        if (mouseX >= mapLeft && mouseX <= mapRight && mouseY >= mapTop && mouseY <= mapBottom) {
            // Преобразуем экранные координаты в мировые
            int worldX = cameraX + (mouseX - centerX) / zoomLevel;
            int worldZ = cameraZ + (mouseY - centerY) / zoomLevel;
            String coordText = "X: " + worldX + " Z: " + worldZ;
            this.textRenderer.drawWithShadow(matrices, coordText, mapLeft + 5, mapBottom - 15, 0xFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isDragging = true;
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
            // Учитываем зум при перемещении камеры
            cameraX -= (int) (deltaX / zoomLevel);
            cameraZ -= (int) (deltaY / zoomLevel);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        // amount > 0 — колёсико вверх (приблизить), amount < 0 — вниз (отдалить)
        if (amount > 0) {
            zoomLevel = Math.min(zoomLevel + 1, 10); // Максимум 10x
        } else if (amount < 0) {
            zoomLevel = Math.max(zoomLevel - 1, 1); // Минимум 1x
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (keyCode == GLFW.GLFW_KEY_M) {
            client.openScreen(null);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_R) {
            if (client.player != null) {
                cameraX = client.player.getBlockPos().getX();
                cameraZ = client.player.getBlockPos().getZ();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean shouldPause() {
        return false;
    }
}
