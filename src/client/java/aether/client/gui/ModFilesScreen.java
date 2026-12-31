package aether.client.gui;

import aether.core.ModFolder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.io.IOException;
import java.util.List;

/** Turns the installed Fabric mod files on or off for the next launch. */
public final class ModFilesScreen extends AetherScreen {
	private final ModFolder folder = new ModFolder(FabricLoader.getInstance().getGameDir().resolve("mods"));
	private List<ModFolder.Entry> entries = List.of();

	public ModFilesScreen(Screen parent) {
		super("Mod Files", parent);
	}

	@Override
	protected void init() {
		super.init();
		refresh();
	}

	private void refresh() {
		try {
			entries = folder.list();
		} catch (IOException e) {
			status = "Could not read the mods folder";
		}
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int from = top + 28, to = top + panelH - 16;
		maxScroll = Math.max(0, entries.size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		for (ModFolder.Entry e : entries) {
			g.drawString(font, font.plainSubstrByWidth(e.name() + " " + e.version(), panelW - 76), left + 8, y + 4, 0xFFFFFFFF, false);
			if (e.locked()) {
				g.drawString(font, "Required", left + panelW - 56, y + 4, 0xFF8888A0, false);
			} else {
				button(g, "file:" + e.id(), e.enabled() ? "ON" : "OFF", left + panelW - 58, y, 52, e.enabled() ? ON : OFF, mouseX, mouseY, () -> {
					try {
						folder.setEnabled(e, !e.enabled());
						status = "Restart the game to apply";
					} catch (IOException | IllegalStateException ex) {
						status = "Could not change " + e.name();
					}
					refresh();
				});
			}
			y += ROW;
		}
		unclip(g);
		if (entries.isEmpty()) g.drawString(font, "No mod files in this instance", left + 8, from + 4, 0xFFB9B9D0, false);
	}
}
