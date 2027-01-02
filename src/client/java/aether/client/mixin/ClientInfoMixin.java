package aether.client.mixin;

import aether.client.Badge;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Options.class)
public class ClientInfoMixin {
	/** Argument 4 is the set of visible skin layers. The full signature is needed for the release jar's names. */
	@ModifyArg(method = "buildPlayerInformation", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ClientInformation;<init>(Ljava/lang/String;ILnet/minecraft/world/entity/player/ChatVisiblity;ZILnet/minecraft/world/entity/HumanoidArm;ZZLnet/minecraft/server/level/ParticleStatus;)V"), index = 4)
	private int aether$mark(int layers) {
		return Badge.enabled() ? layers | Badge.MARK : layers;
	}
}
