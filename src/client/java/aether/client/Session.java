package aether.client;

import aether.client.mixin.MinecraftMixin;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Switches between the launcher's account and offline names. An offline name has no login token,
 * so servers that verify accounts still refuse it.
 */
public final class Session {
	private static User original;
	private static CompletableFuture<ProfileResult> originalProfile;
	private static ProfileKeyPairManager originalKeys;

	private static void remember(Minecraft mc) {
		if (original != null) return;
		MinecraftMixin access = (MinecraftMixin) mc;
		original = mc.getUser();
		originalProfile = access.aether$profile();
		originalKeys = access.aether$keys();
	}

	public static String launcherName(Minecraft mc) {
		return original == null ? mc.getUser().getName() : original.getName();
	}

	public static boolean isLauncher(Minecraft mc) {
		return original == null || mc.getUser() == original;
	}

	public static void useOffline(Minecraft mc, String name) {
		if (mc.level != null) return;
		remember(mc);
		MinecraftMixin access = (MinecraftMixin) mc;
		access.aether$setUser(new User(name, UUIDUtil.createOfflinePlayerUUID(name), "0", Optional.empty(), Optional.empty()));
		access.aether$setProfile(CompletableFuture.completedFuture(null));
		access.aether$setKeys(ProfileKeyPairManager.EMPTY_KEY_MANAGER);
	}

	public static void useLauncher(Minecraft mc) {
		if (mc.level != null || original == null) return;
		MinecraftMixin access = (MinecraftMixin) mc;
		access.aether$setUser(original);
		access.aether$setProfile(originalProfile);
		access.aether$setKeys(originalKeys);
	}

	private Session() {
	}
}
