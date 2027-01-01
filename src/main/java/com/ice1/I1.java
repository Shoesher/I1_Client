package com.ice1;

import com.ice1.constants.RaceMap;
import com.ice1.tools.PositionManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.netty.buffer.ByteBuf;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class I1 implements ModInitializer {
	public static final String MOD_ID = "i1";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(LapPayload.TYPE_LAP, LapPayload.CODEC_LAP);
		PayloadTypeRegistry.serverboundPlay().register(FinishPayload.TYPE_FINISH, FinishPayload.CODEC_FINISH);
		PayloadTypeRegistry.clientboundPlay().register(LeaderboardPayload.TYPE, LeaderboardPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(LapPayload.TYPE_LAP, (payload, context) ->
				PositionManager.getInstance().lapTable.put(context.player().getUUID(), payload.lapCount()));

		ServerPlayNetworking.registerGlobalReceiver(FinishPayload.TYPE_FINISH, (payload, context) -> {
			UUID id = context.player().getUUID();
			if(payload.isFinished()) PositionManager.getInstance().finished.add(id);
			else PositionManager.getInstance().finished.remove(id);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			PositionManager.getInstance().tickRace(server);
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("startrace")
					.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
					.then(Commands.argument("track", StringArgument.word())
							.executes(ctx -> {
								BlockPos start = RaceMap.getInstance().sourceBlocks
										.get(StringArgument.getString(ctx, "track"));
								if(start == null) return 0; // unknown track
								PositionManager.getInstance().startRace(start, ctx.getSource().getServer());
								return 1;
							})));

			dispatcher.register(Commands.literal("stoprace")
					.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
					.executes(ctx -> {
						PositionManager.getInstance().stopRace(ctx.getSource().getServer());
						return 1;
					}));
		});
	}

	//payload classes

	public record LeaderboardPayload(List<String> names) implements CustomPacketPayload {
		public static final Type<LeaderboardPayload> TYPE = new Type<>(
				Identifier.fromNamespaceAndPath("ice1", "leaderboard")
		);

		public static final StreamCodec<ByteBuf, LeaderboardPayload> CODEC =
				StreamCodec.composite(
						ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
						LeaderboardPayload::names,
						LeaderboardPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record LapPayload(int lapCount) implements CustomPacketPayload {
		public static final Type<LapPayload> TYPE_LAP = new Type<>(
				Identifier.fromNamespaceAndPath("ice1", "laps")
		);

		//no label added
		public static final StreamCodec<ByteBuf, LapPayload> CODEC_LAP =
				StreamCodec.composite(
						ByteBufCodecs.VAR_INT, LapPayload::lapCount,
						LapPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE_LAP;
		}
	}

	public record FinishPayload(boolean isFinished) implements CustomPacketPayload {
		public static final Type<FinishPayload> TYPE_FINISH = new Type<>(
				Identifier.fromNamespaceAndPath("ice1", "finish")
		);

		public static final StreamCodec<ByteBuf, FinishPayload> CODEC_FINISH =
				StreamCodec.composite(
						ByteBufCodecs.BOOL, FinishPayload::isFinished,
						FinishPayload::new
				);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE_FINISH;
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
