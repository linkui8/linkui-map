package com.simple.minimap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SimpleMiniMap implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindings.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ChunkScanner.tick();
            KeyBindings.tick();
        });
    }
}
