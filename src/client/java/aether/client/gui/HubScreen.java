package aether.client.gui;

import aether.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** What Right Shift opens in a world: the logo, the mods button and the HUD editor beside it. */
public final class HubScreen extends AetherScreen {
	public HubScreen() {
		super("Aether Client", null);
	}

	/** No panel, the world stays in view. */
	@Override
	void frame(GuiGraphics g, int mouseX, int mouseY) {
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x50000000);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int cx = width / 2, cy = height / 2;
		Ui.logo(g, cx, cy - 42, 56, Ui.WHITE);
		Ui.center(g, "A E T H E R   C L I E N T", cx, cy - 12, Ui.WHITE);
		tile(g, "Edit HUD", Icons.Icon.MOVE, cx - 72, cy + 4, 24, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		tile(g, "Mods", null, cx - 44, cy + 4, 88, mouseX, mouseY, () -> minecraft.setScreen(new ModsScreen(this)));
		tile(g, "Wardrobe", Icons.Icon.SHIRT, cx + 48, cy + 4, 24, mouseX, mouseY, () -> minecraft.setScreen(new WardrobeScreen(this)));
	}

	private void tile(GuiGraphics g, String id, Icons.Icon icon, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("hub" + id, over(mouseX, mouseY, x, y, w, 24) ? 1 : 0);
		Ui.round(g, x, y, w, 24, 8, Ui.mix(0x50FFFFFF, 0xF0FFFFFF, lit));
		Ui.round(g, x + 1, y + 1, w - 2, 22, 7, Ui.mix(0xD0101115, 0xF0303139, lit));
		if (icon == null) Ui.center(g, id, x + w / 2, y + 8, Ui.WHITE);
		else Icons.draw(g, icon, x + w / 2, y + 12, 12, Ui.WHITE);
		zone(id, x, y, w, 24, action);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		// The key that opened it closes it again.
		if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}
}
