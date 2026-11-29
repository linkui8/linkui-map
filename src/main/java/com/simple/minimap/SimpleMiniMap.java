package com.simple.minimap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class SimpleMiniMap implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Регистрируем клавишу
		KeyBindings.register();

		// Тик для сканера и клавиши
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ChunkScanner.tick();
			KeyBindings.tick();
		});

		// Убираем HUD-рендер, так как теперь у нас полноценная карта
		// HudRenderCallback.EVENT.register(new MinimapRenderer());
	}
}