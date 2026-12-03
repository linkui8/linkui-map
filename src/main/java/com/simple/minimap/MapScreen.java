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
    private float zoomLevel = 1.0f;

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

        int blockSize = Math.max(1, (int) zoomLevel);
        int size = blockSize + 1;

        for (Map.Entry<Long, Integer> entry : MapDataStorage.getAllBlocks().entrySet()) {
            long key = entry.getKey();
            int color = entry.getValue();

            int x = MapDataStorage.unpackX(key);
            int y = MapDataStorage.unpackY(key);
            int z = MapDataStorage.unpackZ(key);

            if (Math.abs(y - playerY) > 10) continue;

            int screenX = centerX + (int)((x - cameraX) * zoomLevel);
            int screenY = centerY + (int)((z - cameraZ) * zoomLevel);

            if (screenX < mapLeft || screenX > mapRight || screenY < mapTop || screenY > mapBottom) continue;

            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = ((color >> 24) & 0xFF) / 255f;

            buffer.vertex(matrix, screenX, screenY + size, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + size, screenY + size, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + size, screenY, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX, screenY, 0).color(r, g, b, a).next();
        }

        tessellator.draw();

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();

        int playerScreenX = centerX + (int)((playerX - cameraX) * zoomLevel);
        int playerScreenY = centerY + (int)((playerZ - cameraZ) * zoomLevel);
        if (playerScreenX >= mapLeft && playerScreenX <= mapRight && playerScreenY >= mapTop && playerScreenY <= mapBottom) {
            drawArrow(matrices, playerScreenX, playerScreenY, client.player.yaw);
        }

        int borderColor = 0xFFAAAAAA;
        fill(matrices, mapLeft - 2, mapTop - 2, mapRight + 2, mapTop, borderColor);
        fill(matrices, mapLeft - 2, mapBottom, mapRight + 2, mapBottom + 2, borderColor);
        fill(matrices, mapLeft - 2, mapTop, mapLeft, mapBottom, borderColor);
        fill(matrices, mapRight, mapTop, mapRight + 2, mapBottom, borderColor);

        if (mouseX >= mapLeft && mouseX <= mapRight && mouseY >= mapTop && mouseY <= mapBottom) {
            int worldX = cameraX + (int)((mouseX - centerX) / zoomLevel);
            int worldZ = cameraZ + (int)((mouseY - centerY) / zoomLevel);
            String coordText = "X: " + worldX + " Z: " + worldZ;
            this.textRenderer.drawWithShadow(matrices, coordText, mapLeft + 5, mapBottom - 15, 0xFFFFFF);
        }
    }

    private void drawArrow(MatrixStack matrices, int centerX, int centerY, float yaw) {
        matrices.push();
        matrices.translate(centerX, centerY, 0);
        matrices.multiply(net.minecraft.util.math.Vec3f.POSITIVE_Z.getDegreesQuaternion(-yaw));

        Matrix4f matrix = matrices.peek().getModel();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, VertexFormats.POSITION_COLOR);

        float s = 12.0f;

        // Чёрная обводка
        buffer.vertex(matrix, 0, -s - 2, 0).color(0, 0, 0, 1).next();
        buffer.vertex(matrix, -s * 0.6f - 2, s * 0.5f + 2, 0).color(0, 0, 0, 1).next();
        buffer.vertex(matrix, s * 0.6f + 2, s * 0.5f + 2, 0).color(0, 0, 0, 1).next();
        buffer.vertex(matrix, 0, -s - 2, 0).color(0, 0, 0, 1).next();

        // Жёлтая стрелка
        buffer.vertex(matrix, 0, -s, 0).color(1.0f, 1.0f, 0.0f, 1.0f).next();
        buffer.vertex(matrix, -s * 0.6f, s * 0.5f, 0).color(1.0f, 1.0f, 0.0f, 1.0f).next();
        buffer.vertex(matrix, s * 0.6f, s * 0.5f, 0).color(1.0f, 1.0f, 0.0f, 1.0f).next();
        buffer.vertex(matrix, 0, -s, 0).color(1.0f, 1.0f, 0.0f, 1.0f).next();

        tessellator.draw();

        matrices.pop();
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
            cameraX -= (int)(deltaX / zoomLevel);
            cameraZ -= (int)(deltaY / zoomLevel);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (amount > 0) {
            zoomLevel = Math.min(zoomLevel * 1.25f, 10.0f);
        } else if (amount < 0) {
            zoomLevel = Math.max(zoomLevel / 1.25f, 0.1f);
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
