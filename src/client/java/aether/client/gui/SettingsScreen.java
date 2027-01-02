package aether.client.gui;

import aether.client.Ui;
import aether.client.Hud;
import aether.core.Module;
import aether.core.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.Locale;

/** Every option of one mod. */
public final class SettingsScreen extends AetherScreen {
	private static final int[] COLORS = {0xFFFFFFFF, 0xFF7C5CFF, 0xFF40C8FF, 0xFF45E08A, 0xFFFFD24A, 0xFFFF5D6C};
	private final Module module;

	public SettingsScreen(Screen parent, Module module) {
		super(module.name, parent);
		this.module = module;
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int from = top + 28, to = top + panelH - 26;
		maxScroll = Math.max(0, module.settings.size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		int control = left + panelW / 2, w = panelW / 2 - 10;
		for (Setting s : module.settings.values()) {
			Ui.text(g, s.name, left + 8, y + 4, 0xFFFFFFFF, false);
			switch (s.type) {
				case TOGGLE -> button(g, "opt:" + s.id, s.on() ? "ON" : "OFF", control, y, w, s.on() ? ON : OFF, mouseX, mouseY, () -> s.set(!s.on()));
				case CHOICE -> button(g, "opt:" + s.id, s.choice(), control, y, w, CARD, mouseX, mouseY,
						() -> s.set(s.choices.get((s.choices.indexOf(s.choice()) + 1) % s.choices.size())));
				case COLOR -> {
					int each = w / COLORS.length;
					for (int i = 0; i < COLORS.length; i++) {
						int color = COLORS[i], x = control + i * each;
						if (s.argb() == color) Ui.round(g, x, y, each - 2, 16, 5, 0xFFFFFFFF);
						Ui.round(g, x + 2, y + 2, each - 6, 12, 4, color);
						zone("opt:" + s.id + ":" + i, x, y, each - 2, 16, () -> s.set((double) (color & 0xFFFFFFFFL)));
					}
				}
				case SLIDER -> {
					double part = (s.number() - s.min) / (s.max - s.min);
					Ui.round(g, control, y, w, 16, 6, CARD);
					Ui.round(g, control, y, (float) (w * part), 16, 6, aether.client.Theme.accent());
					String value = s.number() == Math.rint(s.number()) ? String.valueOf((int) s.number()) : String.format(Locale.ROOT, "%.1f", s.number());
					Ui.text(g, value, control + (w - Ui.width(value)) / 2, y + 4, 0xFFFFFFFF, true);
					slide("opt:" + s.id, control, y, w, 16, at -> s.set(Math.round((s.min + at * (s.max - s.min)) * 10) / 10.0));
				}
			}
			y += ROW;
		}
		unclip(g);
		if (module.id.equals("crosshair")) {
			int cx = left + panelW / 4, cy = top + panelH - 50;
			if (cy > from + module.settings.size() * ROW) {
				if (module.setting("outline").on()) Hud.shape(g, module, cx, cy, 0.5f, 0xFF000000);
				Hud.shape(g, module, cx, cy, 0, module.setting("color").argb());
			}
		}
		if (module.id.equals("waypoints")) {
			button(g, "points", "Manage waypoints", left + 6, top + panelH - 40, panelW - 12, CARD, mouseX, mouseY,
					() -> minecraft.setScreen(new WaypointsScreen(this)));
		}
		if (module.id.equals("screenshots")) {
			button(g, "browse", "Browse screenshots", left + 6, top + panelH - 40, panelW - 12, CARD, mouseX, mouseY,
					() -> minecraft.setScreen(new ScreenshotsScreen(this)));
		}
		if (module.id.equals("fpsboost")) {
			int by = from;
			for (aether.client.Boost boost : aether.client.Boost.values()) {
				button(g, "boost:" + boost.name(), boost.label, left + 20, by, panelW - 40, CARD, mouseX, mouseY, () -> {
					boost.apply();
					status = boost.label + " applied";
				});
				by += ROW;
			}
		} else button(g, "toggle", module.enabled ? "Mod is ON" : "Mod is OFF", left + 6, top + panelH - 20, panelW / 2 - 8,
				module.enabled ? ON : OFF, mouseX, mouseY, () -> module.enabled = !module.enabled);
		if (!module.id.equals("fpsboost")) button(g, "reset", "Reset to default", left + panelW / 2 + 2, top + panelH - 20, panelW / 2 - 8, CARD, mouseX, mouseY, module::reset);
	}
}
