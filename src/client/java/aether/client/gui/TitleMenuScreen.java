package aether.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

import java.util.Random;

/** The main menu: an original animated night sky and large touch buttons. */
public final class TitleMenuScreen extends AetherScreen {
	public TitleMenuScreen() {
		super("Aether Client", null);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fillGradient(0, 0, width, height, 0xFF0B0B1A, 0xFF1C1240);
		double t = System.currentTimeMillis() / 1000.0;
		// Slow aurora ribbons.
		for (int x = 0; x < width; x += 3) {
			for (int band = 0; band < 2; band++) {
				int y = (int) (height * (0.22 + band * 0.12) + Math.sin(x / 47.0 + t * (0.5 + band * 0.3)) * 14 + Math.sin(x / 19.0 - t * 0.7) * 5);
				g.fillGradient(x, y, x + 3, y + 36, band == 0 ? 0x357C5CFF : 0x2540C8FF, 0x00000000);
			}
		}
		Random random = new Random(7);
		for (int i = 0; i < 70; i++) {
			int x = (int) ((random.nextInt(2000) + t * (2 + i % 5)) % Math.max(1, width)), y = random.nextInt(Math.max(1, height));
			int alpha = 90 + (int) (80 * Math.sin(t * 2 + i));
			g.fill(x, y, x + 1, y + 1, alpha << 24 | 0xFFFFFF);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Draws its own layout instead of the shared panel.
		clearZones();
		draw(g, mouseX, mouseY);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		String name = "AETHER";
		g.pose().pushMatrix();
		g.pose().translate(width / 2f, height / 2f - 52);
		g.pose().scale(3, 3);
		g.drawString(font, name, -font.width(name) / 2, 0, 0xFFFFFFFF, true);
		g.pose().popMatrix();
		int w = Math.min(180, width - 40), x = (width - w) / 2, y = height / 2 - 18;
		button(g, "single", "Singleplayer", x, y, w, CARD, mouseX, mouseY, () -> minecraft.setScreen(new SelectWorldScreen(this)));
		button(g, "multi", "Multiplayer", x, y + 20, w, CARD, mouseX, mouseY, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
		button(g, "mods", "Aether Mods", x, y + 40, w, ACCENT, mouseX, mouseY, () -> minecraft.setScreen(new ModsScreen(this)));
		button(g, "options", "Options", x, y + 60, w / 2 - 2, CARD, mouseX, mouseY, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
		button(g, "quit", "Quit", x + w / 2 + 2, y + 60, w / 2 - 2, CARD, mouseX, mouseY, minecraft::stop);
		g.drawString(font, "Not affiliated with Mojang or Microsoft", 4, height - 11, 0x90FFFFFF, false);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
