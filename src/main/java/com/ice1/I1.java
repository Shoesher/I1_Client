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
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

public class I1 implements ModInitializer {
	public static final String MOD_ID = "i1";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundConfiguration().register(LapPayload.TYPE_LAP, LapPayload.CODEC_LAP);
		PayloadTypeRegistry.serverboundConfiguration().register(FinishPayload.TYPE_FINISH, FinishPayload.CODEC_FINISH);
		PayloadTypeRegistry.serverboundConfiguration().register(LeaderboardPayload.TYPE, LeaderboardPayload.CODEC);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 10 != 0) return; // twice a second


			//recieve lap data from players that are communicating
			ServerPlayNetworking.registerGlobalReceiver(LapPayload.TYPE_LAP, ((payload, context) ->
				{
					Map<ServerPlayer, Integer> lapTable = PositionManager.getInstance().lapTable;
					ServerPlayer player = context.player();
					int lap = payload.lapCount;
					if(!lapTable.containsKey(player)){
						PositionManager.getInstance().lapTable.put(context.player(), payload.lapCount);
					}
					else{
						PositionManager.getInstance().lapTable.replace(player, lap);
					}
				}
			));

			//recieve finish data from players that are communicating
			ServerPlayNetworking.registerGlobalReceiver(FinishPayload.TYPE_FINISH, ((payload, context) ->
			{
				Map<ServerPlayer, Boolean> finishTable = PositionManager.getInstance().finishTable;
				ServerPlayer player = context.player();
				boolean done = payload.isFinished;
				if(!finishTable.containsKey(player)){
					PositionManager.getInstance().finishTable.put(context.player(), payload.isFinished);
				}
				else{
					PositionManager.getInstance().finishTable.replace(player, done);
				}
			}
			));

			//Send out leaderboard data

		});

		CommandRegistrationCallback.EVENT.register(
			(dispatcher, registryAccess, environment) -> {
				dispatcher.register(
					Commands.literal("racestart").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)) //require op
					.then(Commands.argument("track", StringArgumentType.string())
							.executes(
									//code ran based on context
									ctx -> {
										PositionManager.getInstance().clearTimingTable();
										String trackName = StringArgumentType.getString(ctx, "track");
										Map<String, BlockPos> tracks = RaceMap.getInstance().sourceBlocks;
										if(tracks.containsKey(trackName)){
											PositionManager.getInstance().fillTimingTable(tracks.get(trackName), ctx.getSource().getServer());
										}
										return 1;
									}
							)
					)
				);
			}
		);

		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> {
					dispatcher.register(
							Commands.literal("racestop").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)) //require op
							.executes(
									//code ran based on context
									ctx -> {
										PositionManager.getInstance().clearTimingTable();
										PositionManager.getInstance().clearLaps();
										return 1;
									}
							)
					);
				}
		);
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
