package aether.client.gui;

import aether.client.AetherClient;
import aether.core.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** The Mods Menu: search, categories, one card per mod, and the way to every other screen. */
public final class ModsScreen extends AetherScreen {
	private Module.Category category;
	private String query = "";

	public ModsScreen(Screen parent) {
		super("Aether Mods", parent);
	}

	@Override
	protected void init() {
		super.init();
		EditBox search = new EditBox(font, left + 90, top + 5, panelW - 144, 16, Component.literal("Search"));
		search.setHint(Component.literal("Search"));
		search.setValue(query);
		search.setResponder(s -> {
			query = s;
			scroll = 0;
		});
		addRenderableWidget(search);
		setInitialFocus(search);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		// Only categories that have mods get a tab.
		List<Module.Category> all = AetherClient.MODULES.all().stream().map(m -> m.category).distinct().sorted().toList();
		int tabW = (panelW - 12) / (all.size() + 1), tabY = top + 26;
		for (int i = 0; i <= all.size(); i++) {
			Module.Category c = i == 0 ? null : all.get(i - 1);
			String label = c == null ? "All" : c == Module.Category.HUD ? "HUD" : c == Module.Category.PVP ? "PvP"
					: c.name().charAt(0) + c.name().substring(1).toLowerCase(Locale.ROOT);
			button(g, "tab:" + label, label, left + 6 + i * tabW, tabY, tabW - 2, category == c ? ACCENT : CARD, mouseX, mouseY, () -> {
				category = c;
				scroll = 0;
			});
		}

		List<Module> shown = AetherClient.MODULES.search(query, category);
		int columns = panelW >= 300 ? 3 : 2, cardW = (panelW - 12) / columns, cardH = 42;
		int from = top + 46, to = top + panelH - 26;
		maxScroll = Math.max(0, (shown.size() + columns - 1) / columns * cardH - (to - from));
		clip(g, from, to);
		for (int i = 0; i < shown.size(); i++) {
			Module m = shown.get(i);
			int x = left + 6 + i % columns * cardW, y = from + i / columns * cardH - (int) scroll;
			g.fill(x, y, x + cardW - 4, y + cardH - 4, CARD);
			g.drawString(font, m.name, x + 6, y + 5, 0xFFFFFFFF, false);
			button(g, "mod:" + m.id, m.enabled ? "ON" : "OFF", x + 4, y + 18, cardW - 56, m.enabled ? ON : OFF, mouseX, mouseY, () -> m.enabled = !m.enabled);
			button(g, "set:" + m.id, "Edit", x + cardW - 48, y + 18, 40, ACCENT, mouseX, mouseY,
					() -> minecraft.setScreen(new SettingsScreen(this, m)));
		}
		unclip(g);
		if (shown.isEmpty()) g.drawString(font, "No mods match", left + 8, from + 4, 0xFFB9B9D0, false);

		String[] pages = {"HUD Editor", "Profiles", "Mod Files", "Keybinds"};
		int w = (panelW - 12) / pages.length;
		for (int i = 0; i < pages.length; i++) {
			int page = i;
			button(g, "page:" + pages[i], pages[i], left + 6 + i * w, top + panelH - 20, w - 2, CARD, mouseX, mouseY, () -> minecraft.setScreen(switch (page) {
				case 0 -> new HudEditorScreen(this);
				case 1 -> new ProfilesScreen(this);
				case 2 -> new ModFilesScreen(this);
				default -> new KeybindsScreen(this);
			}));
		}
	}
}
