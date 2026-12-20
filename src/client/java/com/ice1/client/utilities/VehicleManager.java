package com.ice1.client.utilities;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class VehicleManager {
    private static VehicleManager vehicle = null;
    private Minecraft client;
    private AbstractClientPlayer player;
    private Vec3 loggedMovement = new Vec3(0,0,0);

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
        if(vehicle.horizontalCollision && (getVehicleVel(vehicle) > 0)){
            addJumpBoostVector(vehicle, loggedMovement);
        }
        else{
            loggedMovement = vehicle.getDeltaMovement();
        }
    }

    private boolean hasClearSpace(BlockPos targetBlock){
        //Check if blocks above target block are air with block space
        return client.level.getBlockState(targetBlock.above(1)).isAir() && client.level.getBlockState(targetBlock.above(2)).isAir();
    }

    private double getVehicleVel(Entity mainVehicle){
        //returns blocks per second
        return mainVehicle.getDeltaMovement().length()*20;  //Length returns hypot per tick, 20 ticks per second
    }

    private void addJumpBoostVector(Entity mainVehicle, Vec3 loggedMovement){
        Vec3 targetPose = new Vec3(mainVehicle.getX(), mainVehicle.getY() + 1.1, mainVehicle.getZ());
        Vec3 targetVel = new Vec3(loggedMovement.x, 0, loggedMovement.z);
        mainVehicle.setPos(targetPose);
        mainVehicle.setDeltaMovement(targetVel);
    }


    public static VehicleManager getInstance(){
        if(vehicle == null){
            vehicle = new VehicleManager();
        }
        return vehicle;
    }
}