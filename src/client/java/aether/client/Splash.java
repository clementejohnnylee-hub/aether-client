package aether.client;

import net.minecraft.client.gui.GuiGraphics;

/** The loading screen: sky, logo and a progress bar. No text, as fonts are not loaded yet. */
public final class Splash {
	public static void draw(GuiGraphics g, float progress, float alpha) {
		int a = Math.round(255 * Math.max(0, Math.min(1, alpha)));
		// The settings are read after the first frames.
		if (a < 8 || !AetherClient.ready() || !AetherClient.module("menusky").enabled) return;
		int w = g.guiWidth(), h = g.guiHeight();
		g.nextStratum();
		if (a == 255) Ui.sky(g, w, h);
		else g.fill(0, 0, w, h, a << 24 | 0x0B0C14);
		int size = Math.max(32, Math.min(72, h / 4));
		Ui.logo(g, w / 2f, h / 2f - 12, size, Ui.alpha(Theme.tint(), a));
		int bar = Math.min(180, w - 40);
		float left = (w - bar) / 2f;
		Ui.round(g, left, h / 2f + size / 2f + 2, bar, 4, 2, a << 24 | 0x33343E);
		Ui.round(g, left, h / 2f + size / 2f + 2, Math.max(4, bar * Math.max(0, Math.min(1, progress))), 4, 2, Ui.alpha(Theme.tint(), a));
	}
}
