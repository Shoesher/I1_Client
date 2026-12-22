package com.ice1.client.mixin;

import com.ice1.client.utilities.ManageGame.LapManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class PlayerMixin {
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void cancelRacePush(Entity otherEntity, CallbackInfo ci) {
        if (!LapManager.getInstance().timerActive) return;

        Object self = this;
        boolean players = self instanceof Player && otherEntity instanceof Player;
        boolean boats = self instanceof AbstractBoat && otherEntity instanceof AbstractBoat;
        if (players || boats) {
            ci.cancel();
        }
    }
}