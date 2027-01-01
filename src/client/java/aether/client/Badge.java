package aether.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** The Aether mark shown beside your own name. */
public final class Badge {
	private static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("aether", "badge")));

	public static boolean isYou(java.util.UUID id) {
		Minecraft mc = Minecraft.getInstance();
		return AetherClient.module("badge").enabled && mc.player != null && mc.player.getUUID().equals(id);
	}

	public static Component before(Component name) {
		return Component.empty().append(Component.literal("\ue000").withStyle(FONT)).append(" ").append(name);
	}
}
