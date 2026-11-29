package com.simple.minimap;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding openMapKey;

    public static void register() {
        openMapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.simpleminimap.open_map",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.simpleminimap"
        ));
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        while (openMapKey.wasPressed()) {
            client.openScreen(new MapScreen());
        }
    }
}
