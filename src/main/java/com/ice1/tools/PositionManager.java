package com.ice1.tools;

import com.ice1.constants.RaceMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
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

    List<String> getPlayerRankings(){

    }

    

    //find a way to send player rankings

    public static PositionManager getInstance(){
        if(pos == null){
            pos = new PositionManager();
        }
        return pos;
    }
}
