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

            buffer.vertex(matrix, screenX, screenY + blockSize, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + blockSize, screenY + blockSize, 0).color(r, g, b, a).next();
            buffer.vertex(matrix, screenX + blockSize, screenY, 0).color(r, g, b, a).next();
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
        double radians = Math.toRadians(-yaw + 180);
        int s = 6;

        int tipX = centerX + (int)(Math.sin(radians) * s);
        int tipY = centerY - (int)(Math.cos(radians) * s);
        int leftX = centerX + (int)(Math.sin(radians + 2.5) * s * 0.7);
        int leftY = centerY - (int)(Math.cos(radians + 2.5) * s * 0.7);
        int rightX = centerX + (int)(Math.sin(radians - 2.5) * s * 0.7);
        int rightY = centerY - (int)(Math.cos(radians - 2.5) * s * 0.7);

        int minX = Math.min(tipX, Math.min(leftX, rightX));
        int maxX = Math.max(tipX, Math.max(leftX, rightX));
        int minY = Math.min(tipY, Math.min(leftY, rightY));
        int maxY = Math.max(tipY, Math.max(leftY, rightY));

        int color = 0xFFFFFF00;

        for (int y = minY; y <= maxY; y++) {
            int xStart = Integer.MAX_VALUE;
            int xEnd = Integer.MIN_VALUE;
            int[][] edges = {
                {tipX, tipY, leftX, leftY},
                {leftX, leftY, rightX, rightY},
                {rightX, rightY, tipX, tipY}
            };
            for (int[] edge : edges) {
                int x1 = edge[0], y1 = edge[1], x2 = edge[2], y2 = edge[3];
                if ((y1 <= y && y2 >= y) || (y2 <= y && y1 >= y)) {
                    if (y1 == y2) {
                        xStart = Math.min(xStart, Math.min(x1, x2));
                        xEnd = Math.max(xEnd, Math.max(x1, x2));
                    } else {
                        int x = x1 + (int)((double)(y - y1) * (x2 - x1) / (y2 - y1));
                        xStart = Math.min(xStart, x);
                        xEnd = Math.max(xEnd, x);
                    }
                }
            }
            if (xStart <= xEnd) {
                fill(matrices, xStart, y, xEnd + 1, y + 1, color);
            }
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
