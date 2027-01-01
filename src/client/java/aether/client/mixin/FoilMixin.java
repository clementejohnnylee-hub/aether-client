package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class FoilMixin {
	@Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
	private void aether$shiny(CallbackInfoReturnable<Boolean> cir) {
		if (AetherClient.module("shinypots").enabled && ((ItemStack) (Object) this).getItem() instanceof PotionItem) cir.setReturnValue(true);
	}
}
