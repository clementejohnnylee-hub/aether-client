package aether.client.mixin;

import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.CompletableFuture;

/** Lets the account screen swap who the game thinks is playing. */
@Mixin(Minecraft.class)
public interface MinecraftMixin {
	@Mutable
	@Accessor("user")
	void aether$setUser(User user);

	@Accessor("profileFuture")
	CompletableFuture<ProfileResult> aether$profile();

	@Mutable
	@Accessor("profileFuture")
	void aether$setProfile(CompletableFuture<ProfileResult> profile);

	@Accessor("profileKeyPairManager")
	ProfileKeyPairManager aether$keys();

	@Mutable
	@Accessor("profileKeyPairManager")
	void aether$setKeys(ProfileKeyPairManager keys);
}
