package com.ice1.client;

import com.ice1.client.utilities.ManageGame.LapManager;
import com.ice1.client.utilities.ManageGame.LeaderboardManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.ice1.client.utilities.VehicleManager;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class I1Client implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		//Periodic
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null) return;
			if (client.player == null) return;
			LapManager.getInstance().runLapCounter();
			VehicleManager.getInstance().autoClimb(LapManager.getInstance().timerActive);
		});

		ClientReceiveMessageEvents.GAME.register((message, isOverlay) -> {
			//Sends message content to the leaderboard manager list
			if (isOverlay) return;
			LeaderboardManager.getInstance().parseLapData(message.getString());
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("ice1client", "race_leaderboard"),
				(graphics) -> LeaderboardManager.getInstance().displayLeaderboard(graphics)
		);
	}
}