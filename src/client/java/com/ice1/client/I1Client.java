package com.ice1.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.ice1.client.utilities.VehicleManager;

public class I1Client implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		//Periodic
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null) return;
			if (client.player == null) return;
			VehicleManager.getInstance().autoClimb();
		});
	}
}