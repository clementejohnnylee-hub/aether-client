package aether.client;

import aether.core.Module;
import net.minecraft.client.gui.GuiGraphics;

/** The chosen colour and the look of the on-screen panels. Turning the mod off gives the plain look. */
public final class Theme {
	private static final String[] NAMES = {"graphite", "gold", "purple", "teal", "rose", "blue"};
	private static final int[] ACCENTS = {0xFF5A5C66, 0xFFB8892F, 0xFF7C5CD6, 0xFF1F8F88, 0xFFC2527F, 0xFF3670C8};

	public static int accent() {
		Module theme = AetherClient.module("theme");
		if (!theme.enabled) return ACCENTS[0];
		for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(theme.setting("accent").choice())) return ACCENTS[i];
		return ACCENTS[0];
	}

	/** For the logo and headings: white, lightly coloured by the theme. */
	public static int tint() {
		return accent() == ACCENTS[0] ? Ui.WHITE : Ui.mix(accent(), Ui.WHITE, 0.45f);
	}

	public static int back() {
		Module theme = AetherClient.module("theme");
		return theme.enabled ? (int) theme.setting("opacity").number() << 24 : 0x6F000000;
	}

	public static void panel(GuiGraphics g, int w, int h) {
		Module theme = AetherClient.module("theme");
		float radius = theme.enabled ? (float) theme.setting("radius").number() : 0;
		if (radius == 0) g.fill(0, 0, w, h, back());
		else Ui.round(g, 0, 0, w, h, radius, back());
		if (theme.enabled && theme.setting("border").on()) Ui.ring(g, 0, 0, w, h, radius, Ui.alpha(tint(), 0x90));
	}
}
