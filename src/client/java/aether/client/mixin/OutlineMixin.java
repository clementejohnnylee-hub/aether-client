package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelRenderer.class)
public class OutlineMixin {
	@ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private int aether$colour(int color) {
		return AetherClient.module("outline").enabled ? AetherClient.module("outline").setting("color").argb() : color;
	}

	@ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private float aether$width(float width) {
		return AetherClient.module("outline").enabled ? width * (float) AetherClient.module("outline").setting("width").number() : width;
	}
}
