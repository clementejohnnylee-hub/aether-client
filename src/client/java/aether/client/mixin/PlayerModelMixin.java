package aether.client.mixin;

import aether.client.Emotes;
import aether.client.cosmetics.CosmeticLayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void aether$emote(AvatarRenderState state, CallbackInfo ci) {
		// Only your own player carries an outfit, so only it moves.
		if (state.getData(CosmeticLayer.OUTFIT) != null) Emotes.apply((PlayerModel) (Object) this);
	}
}
