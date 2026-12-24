package com.ice1.client.mixin;

import com.ice1.client.utilities.ManageGame.LapManager;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class PlayerCollisions{
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void disableHardCollision(Entity entity, CallbackInfo ci) {
        if (LapManager.getInstance().timerActive && (entity instanceof Boat || entity instanceof AbstractClientPlayer)) {
            ci.cancel();
        }
    }
}