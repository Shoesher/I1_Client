package com.ice1.tools;

import com.ice1.I1;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.*;

public class PositionManager {
    private static PositionManager pos = null;
    Map<BlockPos, Integer> timingTable = new HashMap<>();
    public final Map<UUID, Integer> lapTable = new HashMap<>();
    public final Set<UUID> finished = new HashSet<>();
    private boolean running = false;
    private final Map<UUID, Integer> lastProgress = new HashMap<>();
    private record Standing(String name, int lap, int progress) {}

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Setup command for the server to set a table
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //run once on command
    public void fillTimingTable(BlockPos sourceBlock, MinecraftServer server){
        ServerLevel overworld = server.overworld();
        Deque<BlockPos> queue = new ArrayDeque<>();
        timingTable.put(sourceBlock, 0);
        queue.add(sourceBlock);

        while(!queue.isEmpty()){
            //keep looping until a non source block is near the finish
            BlockPos index = queue.poll();
            for(BlockPos next : getBlocksFromOrigin(index)){
                if(!timingTable.containsKey(next) && (overworld.getBlockState(next).getBlock() == Blocks.RESPAWN_ANCHOR)){
                    //assigns value if valid line
                    timingTable.put(next, timingTable.get(index) + 1);
                    queue.add(next);
                }
            }
        }
    }

    public void startRace(BlockPos start, MinecraftServer server){
        stopRace(server);
        fillTimingTable(start, server);
        running = true;
    }

    public void stopRace(MinecraftServer server){
        running = false;
        timingTable.clear();
        lapTable.clear();
        finished.clear();
        lastProgress.clear();
        broadcast(server, List.of());
    }

    public void tickRace(MinecraftServer server){
        if(!running) return;
        if(!finished.isEmpty() && activeRacers(server).isEmpty()){
            stopRace(server);
            return;
        }
        broadcast(server, getPlayerRankings(server));
    }

    private List<ServerPlayer> activeRacers(MinecraftServer server){
        return getRacers(server.getPlayerList().getPlayers()).stream()
                .filter(p -> lapTable.getOrDefault(p.getUUID(), 0) >= 1)
                .filter(p -> !finished.contains(p.getUUID()))
                .toList();
    }

    private void broadcast(MinecraftServer server, List<String> names){
        I1.LeaderboardPayload payload = new I1.LeaderboardPayload(names);
        for(ServerPlayer player : server.getPlayerList().getPlayers()){
            if(ServerPlayNetworking.canSend(player, I1.LeaderboardPayload.TYPE)){
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    //find the next entry block in the map

    //
    private List<BlockPos> getBlocksFromOrigin(BlockPos origin){
        //change logic so it checks diagonals too
        List<BlockPos> adjBlocks = new ArrayList<>();
        for(Direction dir : Direction.values()){
            //goes to through each direction and gets it's block relative to the origin
            adjBlocks.add(origin.relative(dir));
        }
        return adjBlocks;
    }

    //while your lap count is over 1 you cannot go over

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Live position mapping
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //run every tick
    public List<String> getPlayerRankings(MinecraftServer server){
        List<Standing> standings = new ArrayList<>();

        for (ServerPlayer player : getRacers(server.getPlayerList().getPlayers())) {
            Integer progress = timingTable.get(interpolateBezierPose(player));
            if (progress != null) lastProgress.put(player.getUUID(), progress);

            standings.add(new Standing(
                    player.getScoreboardName(), // their username
                    lapTable.getOrDefault(player, 0),
                    lastProgress.getOrDefault(player.getUUID(), 0)));
        }

        standings.sort(Comparator.comparingInt(Standing::lap)
                .thenComparingInt(Standing::progress)
                .reversed()); // highest first

        return standings.stream().map(Standing::name).toList();
    }

    //do the bottom operations client side every tick and send the found position to the server, let the server sort it out
    BlockPos interpolateBezierPose(ServerPlayer player){
        BlockPos interpolatedPose = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos currentPose = player.getVehicle().blockPosition();
        int maxSteps = 6;

        for (BlockPos p : BlockPos.betweenClosed(
                currentPose.offset(-maxSteps, -5, -maxSteps), currentPose.offset(maxSteps, 0, maxSteps))) {
            double dist = p.distSqr(currentPose);
            if (dist < bestDist && timingTable.containsKey(p)) {
                interpolatedPose = p.immutable();
                bestDist = dist;
            }
        }

        return interpolatedPose;
    }

    //helper methods
    List<ServerPlayer> getRacers(List<ServerPlayer> allPlayers){
        List<ServerPlayer> validPlayers = new ArrayList<>();
        for(ServerPlayer player : allPlayers){
            if(player.getVehicle() != null) validPlayers.add(player);
        }
        return validPlayers;
    }

    public static PositionManager getInstance(){
        if(pos == null){
            pos = new PositionManager();
        }
        return pos;
    }
}
