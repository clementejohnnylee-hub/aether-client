package aether.client.gui;

import aether.client.Ui;
import aether.client.AetherClient;
import aether.client.Hud;
import aether.core.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

/** Drag a mod to move it; drag the square in its corner to resize it. */
public final class HudEditorScreen extends AetherScreen {
	private static final int HANDLE = 8, TOUCH = 6;
	private final Map<Module, int[]> boxes = new LinkedHashMap<>();
	private Module selected;
	private boolean moving, resizing;
	private double grabX, grabY;

	public HudEditorScreen(Screen parent) {
		super("Edit HUD", parent);
	}

	/** Screen box {x, y, width, height} of a mod as last drawn, or null. */
	public int[] box(String id) {
		return boxes.get(AetherClient.module(id));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x50000000);
	}

	/** No panel, the world and the HUD stay in view. */
	@Override
	void frame(GuiGraphics g, int mouseX, int mouseY) {
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		boxes.clear();
		for (Module m : AetherClient.MODULES.all()) {
			if (!m.enabled || m.hud == null) continue;
			int[] b = Hud.draw(g, m, true);
			if (b == null) continue;
			boxes.put(m, b);
			Ui.ring(g, b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, 4, m == selected ? aether.client.Theme.accent() : 0x80FFFFFF);
			if (m == selected) Ui.dot(g, b[0] + b[2], b[1] + b[3], HANDLE / 2f, aether.client.Theme.accent());
		}
		int cx = width / 2, cy = height / 2;
		Ui.logo(g, cx, cy - 44, 44, Ui.WHITE);
		Ui.center(g, "AETHER CLIENT", cx, cy - 20, Ui.WHITE);
		tile(g, "Settings", Icons.Icon.GEAR, cx - 68, cy - 4, 24, mouseX, mouseY, () -> minecraft.setScreen(new KeybindsScreen(this)));
		tile(g, "Mods", null, cx - 40, cy - 4, 80, mouseX, mouseY, () -> minecraft.setScreen(new ModsScreen(this)));
		tile(g, "Wardrobe", Icons.Icon.SHIRT, cx + 44, cy - 4, 24, mouseX, mouseY, () -> minecraft.setScreen(new WardrobeScreen(this)));
		button(g, "reset-hud", "Reset layout", cx - 40, cy + 24, 80, CARD, mouseX, mouseY, () -> {
			AetherClient.MODULES.all().forEach(m -> {
				if (m.hud != null) m.hud.reset();
			});
			selected = null;
		});
		String hint = selected == null ? "Drag a mod to move it" : selected.name + ": drag the corner to resize";
		Ui.center(g, hint, cx, cy + 46, Ui.MUTED);
	}

	private void tile(GuiGraphics g, String id, Icons.Icon icon, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("tile" + id, over(mouseX, mouseY, x, y, w, 22) ? 1 : 0);
		Ui.round(g, x, y, w, 22, 4, Ui.mix(0x50FFFFFF, 0xD0FFFFFF, lit));
		Ui.round(g, x + 1, y + 1, w - 2, 20, 3, Ui.mix(0xE0161618, 0xF0303036, lit));
		if (icon == null) Ui.center(g, "MODS", x + w / 2, y + 7, Ui.WHITE);
		else Icons.draw(g, icon, x + w / 2, y + 11, 12, Ui.WHITE);
		zone(id, x, y, w, 22, action);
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

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = event.x(), y = event.y();
		int[] b = selected == null ? null : boxes.get(selected);
		if (b != null && Math.abs(x - b[0] - b[2]) <= HANDLE && Math.abs(y - b[1] - b[3]) <= HANDLE) {
			resizing = true;
			return true;
		}
		if (onZone(x, y)) return super.mouseClicked(event, doubleClick);
		selected = null;
		for (var e : boxes.entrySet()) {
			Module m = e.getKey();
			int[] size = Hud.size(m.id);
			if (m.hud.contains(x - Hud.MARGIN, y - Hud.MARGIN, width - Hud.MARGIN * 2, height - Hud.MARGIN * 2, size[0], size[1], TOUCH)) {
				selected = m;
				grabX = x - e.getValue()[0];
				grabY = y - e.getValue()[1];
			}
		}
		moving = selected != null;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		int[] b = selected == null ? null : boxes.get(selected);
		if (b == null) return false;
		int[] size = Hud.size(selected.id);
		if (resizing) selected.hud.resize((event.x() - b[0]) / size[0]);
		else if (moving) selected.hud.dragTo(event.x() - grabX - Hud.MARGIN, event.y() - grabY - Hud.MARGIN, width - Hud.MARGIN * 2, height - Hud.MARGIN * 2, size[0], size[1], 5);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		moving = resizing = false;
		return super.mouseReleased(event);
	}
}
