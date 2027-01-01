package aether.client.mixin;

import aether.client.Tweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While freelooking, the mouse or finger turns the camera only. */
@Mixin(Entity.class)
public class EntityTurnMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void aether$freelook(double yaw, double pitch, CallbackInfo ci) {
		if (Tweaks.isLooking() && (Object) this == Minecraft.getInstance().player) {
			Tweaks.look(yaw, pitch);
			ci.cancel();
		}
	}
}
