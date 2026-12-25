package com.ice1.client.utilities.ManageGame;

import com.ice1.client.I1Client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import static com.ibm.icu.impl.ValidIdentifiers.Datatype.x;
import static net.minecraft.world.entity.ai.control.MoveControl.MIN_SPEED;

public class CamManager {
    private static CamManager cam = null;

    private boolean camActive = false;
    private Minecraft client = Minecraft.getInstance();

    public void triggerVelCam() {
//        if (I1Client.resetKey.consumeClick()) {
//            camActive = !camActive;
//        }

        if (!client.options.getCameraType().isFirstPerson()) {
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;

            //calculate roations
            float targetAbsoluteYaw = getVelocityYaw(vehicle.getKnownMovement());

            float smoothedYaw = Mth.rotLerp(0.25F, client.player.getYRot(), targetAbsoluteYaw);
            client.player.setYHeadRot(smoothedYaw);
            client.player.setXRot(client.player.getXRot());
        }
    }

    private float getVelocityYaw(Vec3 vel){
        double xComp = vel.x;
        double zComp = vel.z;
        double delta = Math.atan2(zComp, xComp);
        float velocityYaw = client.player.getYRot();

        if(xComp > 0){
            if(zComp > 0){
                velocityYaw = (float) (90-delta);
            }
            else{
                velocityYaw = (float) (90+delta);
            }
        }
        else if(xComp < 0){
            if(zComp > 0){
                velocityYaw = (float) (270+delta);
            }
            else{
                velocityYaw = (float) (270-delta);
            }
        }
        return velocityYaw;
    }


    public static CamManager getInstance(){
        if(cam == null){
            cam = new CamManager();
        }
        return cam;
    }
}
