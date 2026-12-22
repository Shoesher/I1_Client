package com.ice1.client.mixin;

import com.ice1.client.utilities.ManageGame.LapManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBoat.class)
public class CollisionMixin {
	private static boolean shouldIgnore(Entity other) {
		return LapManager.getInstance().timerActive
				&& (other instanceof AbstractBoat || other instanceof Player);
	}

	@Inject(method = "canCollideWith", at = @At("HEAD"), cancellable = true)
	private void disableOtherCollisions(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (shouldIgnore(entity)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "canVehicleCollide", at = @At("HEAD"), cancellable = true)
	private static void disableHardCollisions(Entity vehicle, Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (vehicle instanceof AbstractBoat && shouldIgnore(entity)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "canBeCollidedWith", at = @At("HEAD"), cancellable = true)
	private static void disableYourCollisions(Entity other, CallbackInfoReturnable<Boolean> cir) {
		if (shouldIgnore(other)) {
			cir.setReturnValue(false);
		}
	}
}