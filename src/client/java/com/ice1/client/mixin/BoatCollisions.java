package com.ice1.client.mixin;

import com.ice1.client.utilities.ManageGame.CamManager;
import com.ice1.client.utilities.ManageGame.LapManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;



@Mixin(AbstractBoat.class)
public abstract class BoatCollisions{
	//decrease collision
	@Inject(method = "canCollideWith(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
	private void disableHardCollision(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if ((entity instanceof Boat || entity instanceof AbstractClientPlayer)) {
			cir.setReturnValue(false);
		}
	}

	//remove head limits
	@Inject(method = "clampRotation", at = @At("HEAD"), cancellable = true)
	private void unlockPassengerHeadYaw(Entity passenger, CallbackInfoReturnable<Float> cir) {
		if(CamManager.getInstance().camActive){
			cir.cancel();
		}
	}

	//remove group friction with starting blocks
	@Inject(method = "getGroundFriction", at = @At("RETURN"), cancellable = true)
	private void changeFriction(CallbackInfoReturnable<Float> cir){
		Entity boat = Minecraft.getInstance().player.getVehicle();
		if(boat != null && LapManager.getInstance().getValidBlock()){
			cir.setReturnValue(0.98f);
		}
	}
}
