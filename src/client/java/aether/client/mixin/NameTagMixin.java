package aether.client.mixin;

import aether.client.AetherClient;
import aether.client.Badge;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public class NameTagMixin {
	@Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("HEAD"), cancellable = true)
	private void aether$own(Avatar avatar, double distance, CallbackInfoReturnable<Boolean> cir) {
		Minecraft mc = Minecraft.getInstance();
		if (AetherClient.module("nametags").enabled && avatar == mc.player && !mc.options.getCameraType().isFirstPerson()) cir.setReturnValue(true);
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void aether$badge(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
		if (state.nameTag != null && avatar instanceof net.minecraft.world.entity.player.Player player && Badge.has(player)) state.nameTag = Badge.before(state.nameTag);
	}
}
