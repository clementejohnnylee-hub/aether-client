package aether.client.mixin;

import aether.client.Tweaks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public class CameraMixin {
	@ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private float aether$yaw(float yaw) {
		return Tweaks.isLooking() ? Tweaks.lookYaw : yaw;
	}

	@ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 1, argsOnly = true)
	private float aether$pitch(float pitch) {
		return Tweaks.isLooking() ? Tweaks.lookPitch : pitch;
	}
}
