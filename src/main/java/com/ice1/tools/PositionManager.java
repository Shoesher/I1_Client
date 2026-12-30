package com.ice1.tools;

import com.ice1.constants.RaceMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PositionManager {
    private static PositionManager pos = null;
    private final RaceMap mainBlockMap = RaceMap.getInstance();
    Map<BlockPos, Integer> timingTable = new HashMap<>();
    List<String> leaderboard = new ArrayList<>();

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Setup command for the server to set a table
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //run once on command
    public void fillTimingTable(BlockPos sourceBlock, MinecraftServer server){
        BlockPos indexedBlock = sourceBlock;
        int mainCounter = 1;
        while(!getFinish(indexedBlock, sourceBlock, server)){
            //keep looping until a non source block is near the finish
            indexedBlock = getNextBlock(indexedBlock, Blocks.RESPAWN_ANCHOR, server, mainCounter);
        }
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
    List<String> getPlayerRankings(MinecraftServer server){
        //create a list of players that are actively in boats
        List<ServerPlayer> racers = getRacers(server.getPlayerList().getPlayers());  //only run after a race has started
        for(ServerPlayer player : racers){
            //sort bezierposes of each player through the timing map
            //return that data
            int trackProg = timingTable.get(interpolateBezierPose(player, server)); //higher is better
        }
    }

    //do the bottom operations client side every tick and send the found position to the server, let the server sort it out
    BlockPos interpolateBezierPose(ServerPlayer player, MinecraftServer server){
        Entity mainVehicle = player.getVehicle();
        BlockPos currentPose = new BlockPos(mainVehicle.getBlockX(), mainVehicle.getVehicle().getBlockY(), player.getVehicle().getBlockZ());
        Direction[] validDirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        //Interpolate closest and compare to logged pose (if multiple same distance choose the closest west)
        List<BlockPos> possiblePoses = getInterpolatedBlocks(currentPose, server);
        if(possiblePoses.size() > 1){
            //get a direction
            for(Direction dir : validDirs){
                if(!possiblePoses.contains(currentPose.relative(dir))){
                    return currentPose.relative(dir);
                    break;
                }
            }
        }
        else{
            return possiblePoses.get(0);
        }
    }

    //helper methods
    List<ServerPlayer> getRacers(List<ServerPlayer> allPlayers){
        List<ServerPlayer> validPlayers = new ArrayList<>();
        for(ServerPlayer player : allPlayers){
            if(player.getVehicle() != null) validPlayers.add(player);
        }
        return validPlayers;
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

    //find a way to send player rankings using payloads

    public static PositionManager getInstance(){
        if(pos == null){
            pos = new PositionManager();
        }
        return pos;
    }
}
