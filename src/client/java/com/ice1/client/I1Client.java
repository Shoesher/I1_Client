package com.ice1.client;

import com.ice1.I1;
import com.ice1.client.utilities.ManageGame.CamManager;
import com.ice1.client.utilities.ManageGame.LapManager;
import com.ice1.client.utilities.ManageGame.LeaderboardManager;
import com.ice1.client.utilities.UIManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.ice1.client.utilities.VehicleManager;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import static org.apache.logging.log4j.Level.CATEGORY;

public class I1Client implements ClientModInitializer {
	public static KeyMapping resetKey;
	public static KeyMapping camKey;
	@Override
	public void onInitializeClient() {
		//Periodic
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null) return;
			if (client.player == null) return;
			LapManager.getInstance().runLapCounter();
			VehicleManager.getInstance().autoClimb();
			LapManager.getInstance().resetLapsManual();
			CamManager.getInstance().triggerCam();
		});

		KeyMapping.Category RESET_CATAGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ice1client", "controls"));
		resetKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.reset.toggle", // The translation key for the key mapping.
						InputConstants.Type.KEYBOARD, // // The type of the keybinding; KEYSYM for keyboard, MOUSE for mouse.
						InputConstants.KEY_GRAVE, // The GLFW keycode of the key.
						RESET_CATAGORY
				)
		);

		KeyMapping.Category CAM_CATAGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ice1client", "cam"));
		camKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.cam.toggle", // The translation key for the key mapping.
						InputConstants.Type.KEYBOARD, // // The type of the keybinding; KEYSYM for keyboard, MOUSE for mouse.
						InputConstants.KEY_MINUS, // The GLFW keycode of the key.
						CAM_CATAGORY
				)
		);

		LevelRenderEvents.START_MAIN.register(context -> CamManager.getInstance().runVelCam());

		ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, timestamp) -> {
			//Sends message content to the leaderboard manager list
			LeaderboardManager.getInstance().parseLapData(message.getString());
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("ice1client", "race_leaderboard"),
				(graphics) -> UIManager.getInstance().displayLeaderboard(graphics)
		);

		ClientPlayNetworking.registerGlobalReceiver(I1.LeaderboardPayload.TYPE, (payload, context) ->
				UIManager.getInstance().setRankings(payload.names()));

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
				UIManager.getInstance().setRankings(null));
	}
}