package aether.client.mixin;

import aether.client.AetherClient;
import java.util.Locale;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntRenderer.class)
public class TntMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/PrimedTnt;Lnet/minecraft/client/renderer/entity/state/TntRenderState;F)V", at = @At("TAIL"))
	private void aether$countdown(PrimedTnt tnt, TntRenderState state, float partialTick, CallbackInfo ci) {
		if (!AetherClient.module("tnt").enabled) return;
		state.nameTag = Component.literal(String.format(Locale.ROOT, "%.1f", Math.max(0, state.fuseRemainingInTicks) / 20));
		state.nameTagAttachment = new Vec3(0, 1, 0);
	}
}
