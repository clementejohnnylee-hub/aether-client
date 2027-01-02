package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Death;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class DeathPoseMixin {
	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("HEAD"))
	private void aether$death(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
		if (AetherClient.module("deathanim").enabled && state.deathTime > 0) {
			Death.pose(pose, state.deathTime);
			// Stops the normal tipping over on top of it.
			state.deathTime = 0;
		}
	}
}
