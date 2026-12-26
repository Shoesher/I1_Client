package com.ice1.client.utilities.ManageGame;

import com.ice1.client.I1Client;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class CamManager {
    private static CamManager cam = null;

    private boolean camActive = false;
    private Minecraft client = Minecraft.getInstance();

    public void triggerCam(){
        if (I1Client.camKey.consumeClick()) {
            camActive = !camActive;
        }
    }

    public void runVelCam() {
        if (!client.options.getCameraType().isFirstPerson() && camActive) {
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;

            Vec3 vel = vehicle.getDeltaMovement();
            if (vel.horizontalDistanceSqr() < 0.001) return;

            float targetAbsoluteYaw = getVelocityYaw(vel);
            //float partialTick = client.getDeltaTracker().getRealtimeDeltaTicks();

            client.player.yHeadRotO = client.player.getYRot();
            float smoothedYaw = Mth.rotLerp(0.35F, client.player.yHeadRotO, targetAbsoluteYaw); //pivot head angle
            client.player.setYRot(smoothedYaw);
            client.player.setYHeadRot(smoothedYaw);
            client.player.setXRot(client.player.getXRot());
        }
    }

    private float getVelocityYaw(Vec3 vel){
        double deg = Math.toDegrees(Mth.atan2(vel.z, vel.x));
        return Mth.wrapDegrees((float) (deg - 90.0));
    }


    public static CamManager getInstance(){
        if(cam == null){
            cam = new CamManager();
        }
        return cam;
    }
}