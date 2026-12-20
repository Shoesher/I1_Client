package com.ice1.client.utilities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

public class VehicleManager {
    private static VehicleManager vehicle = null;
    private Minecraft client;
    private AbstractClientPlayer player;

    private VehicleManager(){
        client = Minecraft.getInstance();
        player = client.player;
    }

    public void manageAcceleration(boolean throttleInput){

    }

    public void manageBraking(boolean brakeInput){

    }

    public void autoClimb(){
        //check if colliding with a block 1 block higher than the entity
        //and check if velocity is above 0
        Entity vehicle = player.getVehicle();
        if(vehicle == null) return;
        if(canAutoJump(vehicle) && (getVehicleVel(vehicle) != 0)){
            addJumpBoostVector(vehicle);
        }
    }

    private boolean canAutoJump(Entity mainVehicle){
        //crate a bounding box around the boat that expands 1 block in all directions
        boolean hasValidCollision = false;
        AABB collisionArea = mainVehicle.getBoundingBox().inflate(1,0,1);
        //Iterate through the corners and check if any of the blocks are currently being collided with
        for(BlockPos indexedBlock : BlockPos.betweenClosed(collisionArea)){
            BlockState state = client.level.getBlockState(indexedBlock);
            if(mainVehicle.isColliding(indexedBlock, state) && hasClearSpace(indexedBlock)){
                hasValidCollision = true;
            }
        }
        return hasValidCollision;
    }

    private boolean hasClearSpace(BlockPos targetBlock){
        //Check if blocks above target block are air with block space
        //initial and final z positions above the target block to check
        Block verticalInit = client.level.getBlockState(new BlockPos(targetBlock.getX(), targetBlock.getY(), targetBlock.getY() +1)).getBlock();
        Block verticalFinal = client.level.getBlockState(new BlockPos(targetBlock.getX(), targetBlock.getY(), targetBlock.getY() + 2)).getBlock();
        if((verticalInit == Blocks.AIR || verticalInit == Blocks.CAVE_AIR || verticalInit == Blocks.VOID_AIR) && (verticalFinal == Blocks.AIR || verticalFinal == Blocks.CAVE_AIR || verticalFinal == Blocks.VOID_AIR)){
            return true;
        }
        else{
            return false;
        }
    }

    private double getVehicleVel(Entity mainVehicle){
        //returns blocks per second
        return mainVehicle.getDeltaMovement().length()*20;  //Length returns hypot per tick, 20 ticks per second
    }

    private void addJumpBoostVector(Entity mainVehicle){
        mainVehicle.addDeltaMovement(0,1.2,0);
    }

    public static VehicleManager getInstance(){
        if(vehicle == null){
            vehicle = new VehicleManager();
        }
        return vehicle;
    }
}