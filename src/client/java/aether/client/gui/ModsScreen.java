package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Ui;
import aether.core.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/** The Mods Menu: tabs on top, profiles down the side, one card per mod. */
public final class ModsScreen extends AetherScreen {
	private static final int SIDE = 80, CARD_H = 70;
	private Module.Category category;
	private String query = "";
	private List<String> profiles = List.of();

	public ModsScreen(Screen parent) {
		super("Aether Client", parent);
	}

	@Override
	protected void init() {
		super.init();
		try {
			profiles = AetherClient.profiles.list().stream().filter(n -> !n.equals(AetherClient.CURRENT)).toList();
		} catch (IOException e) {
			status = "Could not read profiles";
		}
	}

	@Override
	void frame(GuiGraphics g, int mouseX, int mouseY) {
		panel(g);
		Ui.round(g, left, top + 27, panelW, 1, 0, 0x22FFFFFF);
		Ui.round(g, left + SIDE - 1, top + 28, 1, panelH - 28, 0, 0x22FFFFFF);
		Ui.logo(g, left + 16, top + 14, 20, Ui.WHITE);
		Ui.text(g, "AETHER", left + 30, top + 10, Ui.WHITE, false);
		String[] pages = {"Wardrobe", "Profiles", "Mod Files", "Keybinds"};
		String[] labels = {"COSMETICS", "PROFILES", "MOD FILES", "KEYBINDS"};
		int room = panelW - SIDE - 34, w = room / pages.length;
		for (int i = 0; i < pages.length; i++) {
			int page = i;
			button(g, "page:" + pages[i], labels[i], left + SIDE + 4 + i * w, top + 6, w - 4, CARD, mouseX, mouseY, () -> minecraft.setScreen(switch (page) {
				case 0 -> new WardrobeScreen(this);
				case 1 -> new ProfilesScreen(this);
				case 2 -> new ModFilesScreen(this);
				default -> new KeybindsScreen(this);
			}));
		}
		iconButton(g, "back", Icons.Icon.CLOSE, left + panelW - 23, top + 6, mouseX, mouseY, this::onClose);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		sidebar(g, mouseX, mouseY);
		int x0 = left + SIDE + 4, room = panelW - SIDE - 8;

		// Only categories that have mods get a filter.
		List<Module.Category> all = AetherClient.MODULES.all().stream().map(m -> m.category).distinct().sorted().toList();
		int chip = 34;
		for (int i = 0; i <= all.size(); i++) {
			Module.Category c = i == 0 ? null : all.get(i - 1);
			String label = c == null ? "All" : c == Module.Category.HUD ? "HUD" : c == Module.Category.PVP ? "PvP"
					: c.name().charAt(0) + c.name().substring(1).toLowerCase(Locale.ROOT);
			button(g, "tab:" + label, label, x0 + i * (chip + 3), top + 32, chip, category == c ? aether.client.Theme.accent() : CARD, mouseX, mouseY, () -> {
				category = c;
				query = "";
				scroll = 0;
			});
		}
		int sx = x0 + (all.size() + 1) * (chip + 3) + 2, sw = left + panelW - 6 - sx;
		Ui.round(g, sx, top + 32, sw, 16, 5, 0x26FFFFFF);
		Icons.draw(g, Icons.Icon.SEARCH, sx + 8, top + 40, 7, Ui.MUTED);
		Ui.text(g, Ui.trim(query.isEmpty() ? "search..." : query + "_", sw - 18), sx + 15, top + 36, query.isEmpty() ? Ui.MUTED : Ui.WHITE, false);

		List<Module> shown = AetherClient.MODULES.search(query, category);
		int columns = Math.max(2, room / 100), cardW = (room - (columns - 1) * 4) / columns;
		int from = top + 52, to = top + panelH - 5;
		maxScroll = Math.max(0, (shown.size() + columns - 1) / columns * (CARD_H + 5) - (to - from));
		clip(g, from, to);
		for (int i = 0; i < shown.size(); i++) {
			Module m = shown.get(i);
			int x = x0 + i % columns * (cardW + 4), y = from + i / columns * (CARD_H + 5) - (int) scroll;
			if (y > to || y + CARD_H < from) continue;
			float hover = Ui.toward("card" + m.id, over(mouseX, mouseY, x, y, cardW, CARD_H) ? 1 : 0);
			Ui.round(g, x, y, cardW, CARD_H, 6, Ui.mix(0x14FFFFFF, 0x26FFFFFF, hover));
			Ui.ring(g, x, y, cardW, CARD_H, 6, 0x24FFFFFF);
			Icons.draw(g, icon(m.id), x + cardW / 2, y + 15, 18, 0xFFE8E8EC);
			Ui.center(g, Ui.trim(m.name, cardW - 6), x + cardW / 2, y + 28, 0xFFC4C5CC);

			Ui.round(g, x + 1, y + 41, cardW - 2, 13, 0, 0x22FFFFFF);
			Ui.text(g, "Options", x + (cardW - Ui.width("Options")) / 2 - 6, y + 43, Ui.WHITE, false);
			Icons.draw(g, Icons.Icon.GEAR, x + cardW - 10, y + 47, 8, Ui.WHITE);
			zone("set:" + m.id, x + 1, y + 41, cardW - 2, 13, () -> minecraft.setScreen(new SettingsScreen(this, m)));

			float on = Ui.toward("on" + m.id, m.enabled ? 1 : 0);
			Ui.round(g, x + 1, y + 55, cardW - 2, 14, 4, Ui.mix(0xFFA82D4B, ON, on));
			Ui.center(g, m.enabled ? "ENABLED" : "DISABLED", x + cardW / 2, y + 58, Ui.WHITE);
			zone("mod:" + m.id, x + 1, y + 55, cardW - 2, 14, () -> m.enabled = !m.enabled);
		}
		unclip(g);
		if (shown.isEmpty()) Ui.center(g, "No mods match", x0 + room / 2, from + 30, Ui.MUTED);
	}

	/** Saved profiles (tap to load) and the HUD editor. */
	private void sidebar(GuiGraphics g, int mouseX, int mouseY) {
		Ui.text(g, "Profiles", left + 8, top + 33, Ui.MUTED, false);
		int y = top + 46, limit = top + panelH - 26;
		for (String n : profiles) {
			if (y + 16 > limit) break;
			button(g, "side:" + n, Ui.trim(n, SIDE - 18), left + 4, y, SIDE - 9, CARD, mouseX, mouseY, () -> {
				status = "";
				if (AetherClient.profiles.load(n, AetherClient.MODULES)) AetherClient.save();
			});
			y += 18;
		}
		if (profiles.isEmpty()) Ui.text(g, "None saved", left + 8, y + 2, 0xFF6A6B74, false);
		button(g, "page:HUD Editor", "Edit HUD", left + 4, top + panelH - 21, SIDE - 9, aether.client.Theme.accent(), mouseX, mouseY,
				() -> minecraft.setScreen(new HudEditorScreen(this)));
	}

	private static Icons.Icon icon(String id) {
		return switch (id) {
			case "fps" -> Icons.Icon.CHART;
			case "cps", "keystrokes" -> Icons.Icon.KEYS;
			case "ping" -> Icons.Icon.BARS;
			case "coords" -> Icons.Icon.AXES;
			case "compass" -> Icons.Icon.GLOBE;
			case "armor" -> Icons.Icon.SHIELD;
			case "potions" -> Icons.Icon.SPARK;
			case "crosshair" -> Icons.Icon.CROSSHAIR;
			case "sprint" -> Icons.Icon.WIND;
			case "zoom" -> Icons.Icon.ZOOM;
			case "clock", "stopwatch", "playtime", "time" -> Icons.Icon.CLOCK;
			case "days" -> Icons.Icon.CALENDAR;
			case "speed" -> Icons.Icon.BOLT;
			case "memory" -> Icons.Icon.CHART;
			case "server", "biome" -> Icons.Icon.PLANET;
			case "light", "fullbright" -> Icons.Icon.SUN;
			case "saturation", "hurtcam" -> Icons.Icon.HEART;
			case "itemcount", "pack" -> Icons.Icon.FOLDER;
			case "combo", "reach" -> Icons.Icon.SWORD;
			case "waypoints" -> Icons.Icon.TAG;
			case "freelook", "snaplook" -> Icons.Icon.EYE;
			case "weather" -> Icons.Icon.CLOUD;
			case "fov" -> Icons.Icon.CAMERA;
			case "chattime" -> Icons.Icon.CHAT;
			case "screenshots" -> Icons.Icon.CAMERA;
			case "autotext" -> Icons.Icon.CHAT;
			case "hitcolor", "crits" -> Icons.Icon.SWORD;
			case "noparticles", "motionblur" -> Icons.Icon.SPARK;
			case "cooldowns" -> Icons.Icon.CLOCK;
			case "tracker", "items2d" -> Icons.Icon.FOLDER;
			case "pvpinfo", "shinypots" -> Icons.Icon.SWORD;
			case "waila", "nametags" -> Icons.Icon.TAG;
			case "teamview", "tabping" -> Icons.Icon.PEOPLE;
			case "nickhider" -> Icons.Icon.PERSON;
			case "menublur", "fog", "saturation2" -> Icons.Icon.CLOUD;
			case "badge" -> Icons.Icon.SPARK;
			case "theme", "menusky" -> Icons.Icon.SUN;
			case "deathanim" -> Icons.Icon.HEART;
			case "fpsboost" -> Icons.Icon.BOLT;
			default -> Icons.Icon.GRID;
		};
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (query.length() < 20) query += event.codepointAsString();
		scroll = 0;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
			query = query.substring(0, query.length() - 1);
			return true;
		}
		return super.keyPressed(event);
	}
}
