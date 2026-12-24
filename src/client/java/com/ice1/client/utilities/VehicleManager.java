package com.ice1.client.utilities;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public class VehicleManager {
    private static VehicleManager vehicle = null;
    private final Minecraft client;
    private Vec3 loggedMovement = new Vec3(0,0,0);
    private float loggedYRot = 0.0f;

    private VehicleManager(){
        client = Minecraft.getInstance();
    }

    public void autoClimb(){
        //check if colliding with a block 1 block higher than the entity
        //and check if velocity is above 0
        assert client.player != null;
        Entity vehicle = client.player.getVehicle();
        if(vehicle == null) return;

        if(hasClearSpace(getCollisionBlocks(vehicle.getBoundingBox()))){
            addJumpBoostVector(vehicle, loggedMovement, loggedYRot);
        }
        else if(hasValidDrop(vehicle)){
            addDropBoostVector(vehicle, loggedMovement, loggedYRot);
        }
        else{
            loggedMovement = vehicle.getDeltaMovement();
            loggedYRot = vehicle.getYRot();
        }
    }

    private boolean hasClearSpace(List<BlockPos> targetBlocks){
        //Check if blocks above target block are air with block space
        boolean isValid = false;
        for(BlockPos indexBlock: targetBlocks){
            assert client.level != null;
            boolean clearSpace = client.level.getBlockState(indexBlock.above(1)).isAir();
            if((client.level.getBlockState(indexBlock).is(BlockTags.ICE) && (clearSpace))){
                isValid = true;
            }
        }
        return isValid;
    }

    private boolean hasValidDrop(Entity mainVehicle){
        return client.level.getBlockState(mainVehicle.getOnPos()).isAir();
    }

    private List<BlockPos> getCollisionBlocks(AABB hitbox){
        AABB collisionBox = hitbox.inflate(0.15,0,0.15);
        List<BlockPos> collidedBlocks = new ArrayList<>();
        BlockPos minPos = BlockPos.containing(collisionBox.minX, collisionBox.minY, collisionBox.minZ);
        BlockPos maxPos = BlockPos.containing(collisionBox.maxX, collisionBox.maxY, collisionBox.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(minPos, maxPos)) {
            assert client.level != null;
            BlockState state = client.level.getBlockState(pos);
            if (state.isAir()) continue;

            VoxelShape collisionShape = state.getCollisionShape(client.level, pos);
            if (!collisionShape.isEmpty()) {
                AABB blockWorldBox = collisionShape.bounds().move(pos);
                if (collisionBox.intersects(blockWorldBox)) {
                    collidedBlocks.add(pos.immutable());
                }
            }
        }
        return collidedBlocks;
    }

    private double getVehicleVel(Entity mainVehicle){
        //returns blocks per second
        return mainVehicle.getDeltaMovement().length()*20;  //Length returns hypot per tick, 20 ticks per second
    }

    public double getVel(Entity mainVehicle){
        if(mainVehicle == null) return 0;
        else{
            return mainVehicle.getDeltaMovement().length()*20;
        }
    }

    private void addJumpBoostVector(Entity mainVehicle, Vec3 loggedMovement, float loggedYRot){
        Vec3 targetPose = new Vec3(mainVehicle.getX(), mainVehicle.getY() + 1.1, mainVehicle.getZ());
        Vec3 targetVel = new Vec3(loggedMovement.x, 0, loggedMovement.z);
        mainVehicle.setPos(targetPose);
        mainVehicle.setDeltaMovement(targetVel);
        mainVehicle.setYRot(loggedYRot);
    }

    private void addDropBoostVector(Entity mainVehicle, Vec3 loggedMovement, float loggedYRot){
        //Vec3 targetPose = new Vec3(mainVehicle.getX(), mainVehicle.getY() - 1, mainVehicle.getZ());
        Vec3 targetVel = new Vec3(loggedMovement.x, -10, loggedMovement.z);
        //mainVehicle.setPos(targetPose);
        mainVehicle.setDeltaMovement(targetVel);
        mainVehicle.setYRot(loggedYRot);
    }


    public static VehicleManager getInstance(){
        if(vehicle == null){
            vehicle = new VehicleManager();
        }
        return vehicle;
    }
}