package aether.client.mixin;

import aether.client.AetherClient;
import net.minecraft.client.Minecraft;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Swaps your own name in any text as it is drawn. Nothing that is sent changes. */
@Mixin(StringDecomposer.class)
public class NickMixin {
	@ModifyVariable(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
			at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private static String aether$hide(String text) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.getUser() == null || !AetherClient.module("nickhider").enabled) return text;
		return text.replace(mc.getUser().getName(), AetherClient.module("nickhider").setting("name").choice());
	}
}
