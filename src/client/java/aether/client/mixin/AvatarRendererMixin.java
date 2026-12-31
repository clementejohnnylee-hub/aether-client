package aether.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.resources.Identifier;
import aether.client.cosmetics.CapeArt;
import aether.client.cosmetics.Cosmetic;
import aether.client.cosmetics.CosmeticLayer;
import aether.client.cosmetics.Wardrobe;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void aether$cosmetics(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		if (avatar != Minecraft.getInstance().player) {
			state.setData(CosmeticLayer.OUTFIT, null);
			return;
		}
		state.setData(CosmeticLayer.OUTFIT, Wardrobe.outfit());
		Cosmetic cape = Wardrobe.equipped(Cosmetic.Slot.CAPE);
		if (cape == null) return;
		Identifier id = CapeArt.texture(cape, Wardrobe.capeColor(cape), Wardrobe.time());
		ClientAsset.ResourceTexture texture = new ClientAsset.ResourceTexture(id, id);
		PlayerSkin skin = state.skin;
		state.skin = new PlayerSkin(skin.body(), texture, texture, skin.model(), skin.secure());
		state.showCape = true;
	}
}
