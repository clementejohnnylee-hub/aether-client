package aether.client.gui;

import aether.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** A quiet main menu over the slowly turning, blurred world, with shortcuts round the edges. */
public final class TitleMenuScreen extends AetherScreen {
	public TitleMenuScreen() {
		super("Aether Client", null);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		renderPanorama(g, partialTick);
		renderBlurredBackground(g);
		g.fill(0, 0, width, height, 0x38000000);
	}

	@Override
	void frame(GuiGraphics g, int mouseX, int mouseY) {
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int cx = width / 2, mid = height / 2;
		int logo = Math.max(28, Math.min(64, mid - 34));
		Ui.logo(g, cx, mid - 24 - logo / 2f, logo, aether.client.Theme.tint());
		Ui.center(g, "AETHER CLIENT", cx, mid - 22, Ui.WHITE);
		String account = minecraft.getUser().getName();
		int chip = Ui.width(account) + 26;
		Ui.round(g, 6, 6, chip, 17, 3, over(mouseX, mouseY, 6, 6, chip, 17) ? 0x66FFFFFF : 0x30FFFFFF);
		zone("account", 6, 6, chip, 17, () -> minecraft.setScreen(new AccountsScreen(this)));
		Icons.draw(g, Icons.Icon.PERSON, 15, 14, 9, Ui.WHITE);
		Ui.text(g, account, 24, 10, Ui.WHITE, false);

		int w = Math.min(200, width - 40);
		wide(g, "single", "SINGLEPLAYER", cx - w / 2, mid, w, mouseX, mouseY, () -> minecraft.setScreen(new SelectWorldScreen(this)));
		wide(g, "multi", "MULTIPLAYER", cx - w / 2, mid + 22, w, mouseX, mouseY, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));

		iconButton(g, "mods", Icons.Icon.GRID, cx - 41, height - 26, mouseX, mouseY, () -> minecraft.setScreen(new ModsScreen(this)));
		iconButton(g, "wardrobe", Icons.Icon.SHIRT, cx - 19, height - 26, mouseX, mouseY, () -> minecraft.setScreen(new WardrobeScreen(this)));
		iconButton(g, "options", Icons.Icon.GEAR, cx + 3, height - 26, mouseX, mouseY, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
		iconButton(g, "language", Icons.Icon.GLOBE, cx + 25, height - 26, mouseX, mouseY,
				() -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager())));
		iconButton(g, "quit", Icons.Icon.CLOSE, width - 25, 8, mouseX, mouseY, minecraft::stop);
		Ui.text(g, "Aether Client 1.21.11", 6, height - 12, 0x90FFFFFF, false);
	}

	private void wide(GuiGraphics g, String id, String label, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("title" + id, over(mouseX, mouseY, x, y, w, 17) ? 1 : 0);
		Ui.round(g, x, y, w, 17, 4, Ui.mix(0x30FFFFFF, 0x66FFFFFF, lit));
		Ui.ring(g, x, y, w, 17, 4, Ui.mix(0x40FFFFFF, 0xD0FFFFFF, lit));
		Ui.center(g, label, x + w / 2, y + 5, Ui.WHITE);
		zone(id, x, y, w, 17, action);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
