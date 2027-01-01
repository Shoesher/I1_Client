package com.ice1.tools;

import com.ice1.I1;
import com.ice1.constants.RaceMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.*;

public class PositionManager {
    private static PositionManager pos = null;
    private final RaceMap mainBlockMap = RaceMap.getInstance();
    Map<BlockPos, Integer> timingTable = new HashMap<>();
    public Map<ServerPlayer, Integer> lapTable = new HashMap<>();
    public Map<ServerPlayer, Boolean> finishTable = new HashMap<>();
    List<String> leaderboard = new ArrayList<>();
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

    public void clearTimingTable(){
        timingTable.clear();
    }

    public void clearLaps(){
        lapTable.clear();
    }

    public void clearFinish(){
        finishTable.clear();
    }

    public void clearLeaderboard(){
        leaderboard.clear();
    }

    //finish condition, forces count to go ahead after the source block
    private boolean getFinish(BlockPos origin, BlockPos source, MinecraftServer server){
        List<BlockPos> adjBlocks = getBlocksFromOrigin(origin);
        boolean validFinish = false;
        for(BlockPos pos : adjBlocks){
            if((mainBlockMap.isReverse.containsKey(server.overworld().getBlockState(pos).getBlock()))  && !(source == origin)){
                validFinish = true;
            }
        }
        return validFinish;
    }

    //find the next entry block in the map
    private BlockPos getNextBlock(BlockPos origin, Block targetBlock, MinecraftServer server, int counter){
        BlockPos nextLogged = null;
        List<BlockPos> adjBlocks = getBlocksFromOrigin(origin);
        //also try getting blocks states with aabb boxes
        for(BlockPos pos : adjBlocks){
            if((server.overworld().getBlockState(origin).getBlock() == targetBlock) && (!timingTable.containsKey(pos))){
                nextLogged = pos;
                counter += 1;
                timingTable.put(nextLogged, counter);
            }
        }
        return nextLogged;
    }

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
            Integer progress = timingTable.get(interpolateBezierPose(player, server));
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
    BlockPos interpolateBezierPose(ServerPlayer player, MinecraftServer server){
        BlockPos interpolatedPose = null;
        Entity mainVehicle = player.getVehicle();
        BlockPos currentPose = new BlockPos(mainVehicle.getBlockX(), mainVehicle.getVehicle().getBlockY(), player.getVehicle().getBlockZ());
        Direction[] validDirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        int maxSteps = 5;

        for(int steps = 1; steps <= maxSteps; steps++){
            BlockPos below = currentPose.below(steps);
            if (timingTable.containsKey(below)) return below;
            for (Direction dir : validDirs) {
                BlockPos side = below.relative(dir);
                if (timingTable.containsKey(side)) return side;
            }
        }
        return null;
    }

    //helper methods
    List<ServerPlayer> getRacers(List<ServerPlayer> allPlayers){
        List<ServerPlayer> validPlayers = new ArrayList<>();
        for(ServerPlayer player : allPlayers){
            if(player.getVehicle() != null) validPlayers.add(player);
        }
        return validPlayers;
    }

    public void endRace(){
            clearLaps();
            clearTimingTable();
            clearFinish();
            clearLeaderboard();
    }

    public boolean isRaceFinished(MinecraftServer server){
        boolean isDone = true;
        for(ServerPlayer player : getRacers(server.getPlayerList().getPlayers())){
            if(!finishTable.get(player)){
                isDone = false;
                break;
            }
        }
        return isDone;
    }

    //get candidate blocks
    List<BlockPos> getInterpolatedBlocks(BlockPos currentPose, MinecraftServer server){
        Direction[] validDirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        List<BlockPos> interpolatedBlocks = new ArrayList<>();
        int steps = 1;
        boolean inflate = true;
        while(inflate){
            for(Direction dir : validDirs){
                BlockPos candidate = currentPose.below(steps).relative(dir);
                if(server.overworld().getBlockState(candidate).getBlock() == Blocks.RESPAWN_ANCHOR){
                    interpolatedBlocks.add(candidate);
                    inflate = false;
                }
                else{
                    steps += 1;
                }
            }
        }
        return interpolatedBlocks;
    }

    private void sendLeaderboard(MinecraftServer server){
        List<String> ranked = getPlayerRankings(server);
        I1.LeaderboardPayload payload = new I1.LeaderboardPayload(List.copyOf(ranked));

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (ServerPlayNetworking.canSend(player, I1.LeaderboardPayload.TYPE)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public void runRace(MinecraftServer server){
        if(!isRaceFinished(server)){
            sendLeaderboard(server);
        }
        else{
            //clear once and send all clients a blank leaderboard
            endRace();
            sendLeaderboard(server);
        }
    }

    //find a way to send player rankings using payloads
    public static PositionManager getInstance(){
        if(pos == null){
            pos = new PositionManager();
        }
        return pos;
    }
}
