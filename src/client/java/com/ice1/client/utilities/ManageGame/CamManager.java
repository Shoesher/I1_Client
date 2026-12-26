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

    public void triggerVelCam() {
        if (I1Client.resetKey.consumeClick()) {
            camActive = !camActive;
        }

        if (!client.options.getCameraType().isFirstPerson()) {
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;

            Vec3 vel = vehicle.getKnownMovement();
            if (vel.horizontalDistanceSqr() < 0.0001) return;

            float targetAbsoluteYaw = getVelocityYaw(vel);

            client.player.yRotO = client.player.getYRot();
            float smoothedYaw = Mth.rotLerp(0.25F, client.player.getYRot(), targetAbsoluteYaw);
            client.player.setYRot(smoothedYaw);
            client.player.setYHeadRot(smoothedYaw);
            client.player.setXRot(client.player.getXRot());
        }
    }

    public void renderCam(){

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