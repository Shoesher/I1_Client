package com.ice1.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class I1Client implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		//Periodic
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null) return;
			if (client.player == null) return;

		});
	}
}