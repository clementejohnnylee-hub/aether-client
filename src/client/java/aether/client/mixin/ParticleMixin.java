package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void aether$hide(CallbackInfo ci) {
		if (AetherClient.module("noparticles").enabled) ci.cancel();
	}
}
