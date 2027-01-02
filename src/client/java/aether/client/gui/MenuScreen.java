package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Boost;
import aether.client.Theme;
import aether.client.Ui;
import aether.core.Module;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

import java.util.List;

/** The client's settings: General, Performance and Controls. */
public final class MenuScreen extends AetherScreen {
	private static final String[] PAGES = {"General", "Performance", "Controls"};
	private static final int SIDE = 84;
	private String page = PAGES[0];
	private boolean confirmReset;
	private int y, x, w;

	public MenuScreen(Screen parent) {
		super("Settings", parent);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		for (int i = 0; i < PAGES.length; i++) {
			String name = PAGES[i];
			button(g, "menu:" + name, name, left + 6, top + 28 + i * 20, SIDE - 10, name.equals(page) ? Theme.accent() : CARD, mouseX, mouseY, () -> {
				page = name;
				scroll = 0;
				confirmReset = false;
				status = "";
			});
		}
		int from = top + 28, to = top + panelH - (status.isEmpty() ? 6 : 16);
		x = left + SIDE + 4;
		w = panelW - SIDE - 12;
		y = from - (int) scroll;
		clip(g, from, to);
		switch (page) {
			case "Performance" -> performance(g, mouseX, mouseY);
			case "Controls" -> controls(g, mouseX, mouseY);
			default -> general(g, mouseX, mouseY);
		}
		maxScroll = Math.max(0, y + (int) scroll - from - (to - from));
		unclip(g);
	}

	private void general(GuiGraphics g, int mouseX, int mouseY) {
		var o = minecraft.options;
		Module theme = AetherClient.module("theme");
		heading(g, "GENERAL");
		toggle(g, "mainmenu", "Aether main menu", theme.setting("mainmenu").on(), mouseX, mouseY,
				() -> theme.setting("mainmenu").set(!theme.setting("mainmenu").on()));
		module(g, "badge", "Logo by your name", mouseX, mouseY);
		module(g, "menusky", "Aether sky and loading screen", mouseX, mouseY);
		toggle(g, "subtitles", "Subtitles", o.showSubtitles().get(), mouseX, mouseY, () -> o.showSubtitles().set(!o.showSubtitles().get()));

		heading(g, "HUD");
		var accent = theme.setting("accent");
		choice(g, "accent", "Theme colour", accent.choice(), mouseX, mouseY,
				() -> accent.set(accent.choices.get((accent.choices.indexOf(accent.choice()) + 1) % accent.choices.size())));
		int scale = o.guiScale().get();
		choice(g, "scale", "GUI scale", scale == 0 ? "Auto" : String.valueOf(scale), mouseX, mouseY, () -> {
			o.guiScale().set((scale + 1) % 5);
			o.save();
			minecraft.resizeDisplay();
		});

		heading(g, "HUD PRESETS");
		int third = (w - 8) / 3;
		button(g, "preset:default", "Default", x, y, third, CARD, mouseX, mouseY, () -> preset(null));
		button(g, "preset:minimal", "Minimal", x + third + 4, y, third, CARD, mouseX, mouseY, () -> preset(List.of("fps", "cps", "ping")));
		button(g, "preset:pvp", "PvP HUD", x + (third + 4) * 2, y, third, CARD, mouseX, mouseY,
				() -> preset(List.of("fps", "cps", "ping", "keystrokes", "armor", "potions", "reach", "combo")));
		y += 20;

		heading(g, "MORE");
		wide(g, "game-options", "Minecraft options", mouseX, mouseY, () -> minecraft.setScreen(new OptionsScreen(this, o)));
		wide(g, "f3", "F3 debug screen", mouseX, mouseY, () -> {
			if (minecraft.level == null) {
				status = "Join a world first";
				return;
			}
			minecraft.setScreen(null);
			minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
		});
		// Two taps, so a stray one does not wipe the settings.
		wide(g, "reset-all", confirmReset ? "Tap again to reset every mod" : "Reset all mods", mouseX, mouseY, () -> {
			if (confirmReset) AetherClient.MODULES.all().forEach(Module::reset);
			confirmReset = !confirmReset;
		});
	}

	private void performance(GuiGraphics g, int mouseX, int mouseY) {
		var o = minecraft.options;
		heading(g, "PRESETS  -  " + minecraft.getFps() + " FPS NOW");
		for (Boost boost : Boost.values()) {
			wide(g, "boost:" + boost.name(), boost.label, mouseX, mouseY, () -> {
				boost.apply();
				status = boost.label + " applied";
			});
		}
		heading(g, "VIDEO");
		toggle(g, "vsync", "VSync", o.enableVsync().get(), mouseX, mouseY, () -> o.enableVsync().set(!o.enableVsync().get()));
		toggle(g, "shadows", "Entity shadows", o.entityShadows().get(), mouseX, mouseY, () -> o.entityShadows().set(!o.entityShadows().get()));
		toggle(g, "lighting", "Smooth lighting", o.ambientOcclusion().get(), mouseX, mouseY,
				() -> o.ambientOcclusion().set(!o.ambientOcclusion().get()));
		int distance = o.renderDistance().get();
		choice(g, "distance", "Render distance", distance + " chunks", mouseX, mouseY,
				() -> o.renderDistance().set(next(new int[] {2, 4, 6, 8, 10, 12}, distance)));
		int limit = o.framerateLimit().get();
		choice(g, "maxfps", "Max FPS", limit >= 260 ? "No limit" : String.valueOf(limit), mouseX, mouseY,
				() -> o.framerateLimit().set(next(new int[] {30, 60, 90, 120, 260}, limit)));
	}

	private void controls(GuiGraphics g, int mouseX, int mouseY) {
		var o = minecraft.options;
		heading(g, "AETHER KEYS");
		KeyMapping[] keys = {AetherClient.menuKey, AetherClient.zoomKey, AetherClient.emoteKey, AetherClient.lookKey, AetherClient.snapKey,
				AetherClient.watchKey, AetherClient.waypointKey, AetherClient.textKey};
		String[] names = {"Open Mods Menu", "Zoom", "Emote Wheel", "Freelook", "Snaplook", "Stopwatch", "Add Waypoint", "Auto Text"};
		for (int i = 0; i < keys.length; i++) {
			String bound = keys[i].getTranslatedKeyMessage().getString();
			Ui.text(g, names[i], x + 2, y + 2, Ui.WHITE, false);
			Ui.text(g, bound, x + w - 4 - Ui.width(bound), y + 2, Theme.tint(), false);
			y += 13;
		}
		y += 3;
		wide(g, "change-keys", "Change Aether keys", mouseX, mouseY, () -> minecraft.setScreen(new KeybindsScreen(this)));
		wide(g, "game-keys", "Minecraft keybinds", mouseX, mouseY, () -> minecraft.setScreen(new KeyBindsScreen(this, o)));
		heading(g, "MOVEMENT");
		toggle(g, "autojump", "Auto jump", o.autoJump().get(), mouseX, mouseY, () -> o.autoJump().set(!o.autoJump().get()));
		toggle(g, "rawmouse", "Raw mouse input", o.rawMouseInput().get(), mouseX, mouseY, () -> o.rawMouseInput().set(!o.rawMouseInput().get()));
		module(g, "sprint", "Toggle sprint", mouseX, mouseY);
		module(g, "sneak", "Toggle sneak", mouseX, mouseY);
	}

	private void preset(List<String> on) {
		for (Module m : AetherClient.MODULES.all()) {
			if (m.hud == null) continue;
			if (on == null) m.reset();
			else m.enabled = on.contains(m.id);
		}
		status = "HUD preset applied";
	}

	private static int next(int[] values, int now) {
		for (int value : values) if (value > now) return value;
		return values[0];
	}

	private void heading(GuiGraphics g, String text) {
		Ui.text(g, text, x + 2, y + 3, Theme.tint(), false);
		y += 15;
	}

	private void wide(GuiGraphics g, String id, String label, int mouseX, int mouseY, Runnable action) {
		button(g, id, label, x, y, w, CARD, mouseX, mouseY, action);
		y += 19;
	}

	private void toggle(GuiGraphics g, String id, String label, boolean on, int mouseX, int mouseY, Runnable action) {
		Ui.text(g, label, x + 2, y + 4, Ui.WHITE, false);
		button(g, id, on ? "ON" : "OFF", x + w - 46, y, 46, on ? ON : OFF, mouseX, mouseY, action);
		y += 19;
	}

	private void module(GuiGraphics g, String id, String label, int mouseX, int mouseY) {
		Module m = AetherClient.module(id);
		toggle(g, "module:" + id, label, m.enabled, mouseX, mouseY, () -> m.enabled = !m.enabled);
	}

	private void choice(GuiGraphics g, String id, String label, String value, int mouseX, int mouseY, Runnable action) {
		Ui.text(g, label, x + 2, y + 4, Ui.WHITE, false);
		button(g, id, value, x + w - 80, y, 80, CARD, mouseX, mouseY, action);
		y += 19;
	}
}
