package aether.client;

import aether.client.mixin.AvatarAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The Aether mark beside the names of people using Aether.
 *
 * Aether players set the one unused bit of the skin-layer options, which the server already passes
 * on to everyone nearby. There is no Aether server, and other players see nothing different.
 */
public final class Badge {
	public static final int MARK = 0x80;
	private static final Style FONT = Style.EMPTY.withColor(0x78BEFF)
			.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("aether", "badge")));
	private static final Set<UUID> SEEN = new HashSet<>();
	private static boolean sent = true;

	public static boolean enabled() {
		return !AetherClient.ready() || AetherClient.module("badge").enabled;
	}

	/** Whether the server's copy of this player carries the mark. */
	public static boolean marked(Player player) {
		return (player.getEntityData().get(AvatarAccessor.aether$skinLayers()) & MARK) != 0;
	}

	public static boolean has(Player player) {
		if (!enabled()) return false;
		return player == Minecraft.getInstance().player || marked(player);
	}

	/** For the Tab list, where only players who have been near you can be recognised. */
	public static boolean has(UUID id) {
		Minecraft mc = Minecraft.getInstance();
		if (!enabled()) return false;
		if (mc.player != null && id.equals(mc.player.getUUID())) return true;
		Player player = mc.level == null ? null : mc.level.getPlayerByUUID(id);
		if (player != null) {
			if (marked(player)) SEEN.add(id);
			else SEEN.remove(id);
		}
		return SEEN.contains(id);
	}

	/** Tells the server again when the mod is switched on or off. */
	static void tick(Minecraft mc) {
		if (mc.player == null) {
			SEEN.clear();
			return;
		}
		if (sent != enabled()) {
			sent = enabled();
			mc.options.broadcastOptions();
		}
	}

	public static Component before(Component name) {
		return Component.empty().append(Component.literal("\ue000").withStyle(FONT)).append(" ").append(name);
	}
}
