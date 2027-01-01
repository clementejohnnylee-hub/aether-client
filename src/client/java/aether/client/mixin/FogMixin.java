package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public class FogMixin {
	@ModifyVariable(method = "getBuffer", at = @At("HEAD"), argsOnly = true)
	private FogRenderer.FogMode aether$clear(FogRenderer.FogMode mode) {
		return mode == FogRenderer.FogMode.WORLD && AetherClient.module("fog").enabled ? FogRenderer.FogMode.NONE : mode;
	}
}
