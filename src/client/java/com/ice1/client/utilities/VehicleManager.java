package com.ice1.client.utilities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public class VehicleManager {
    private static VehicleManager vehicle = null;
    private Minecraft client;
    private AbstractClientPlayer player;
    private Entity mainVehicle;
    public double boatVel = 0;  //Blocks per second

    private VehicleManager(){
        client = Minecraft.getInstance();
        player = client.player;
        mainVehicle = player.getVehicle();
    }

    public void manageAcceleration(boolean throttleInput){

    }

    public void manageBraking(boolean brakeInput){

    }

    public void autoClimb(){
        //if the player boat detects a collision
        //Check if the coordinate directly in front is exactly one block elevated on the z axis
        //if it is add a jump vector
        BlockPos targetBlock = player.getOnPos();
        if(mainVehicle.isColliding(targetBlock, client.level.getBlockState(targetBlock)) || mainVehicle.minorHorizontalCollision){
            if(){

            }
        }
    }

    public static VehicleManager getInstance(){
        if(vehicle == null){
            vehicle = new VehicleManager();
        }
        return vehicle;
    }
}