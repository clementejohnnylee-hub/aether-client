package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Hud;
import aether.core.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** Drag a mod to move it; drag the square in its corner to resize it. */
public final class HudEditorScreen extends Screen {
	private static final int HANDLE = 8, TOUCH = 6;
	private final Screen parent;
	private final Map<Module, int[]> boxes = new LinkedHashMap<>();
	private Module selected;
	private boolean moving, resizing;
	private double grabX, grabY;

	public HudEditorScreen(Screen parent) {
		super(Component.literal("Edit HUD"));
		this.parent = parent;
	}

	/** Screen box {x, y, width, height} of a mod as last drawn, or null. */
	public int[] box(String id) {
		return boxes.get(AetherClient.module(id));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		boxes.clear();
		for (Module m : AetherClient.MODULES.all()) {
			if (!m.enabled || m.hud == null) continue;
			int[] b = Hud.draw(g, m, true);
			if (b == null) continue;
			boxes.put(m, b);
			g.renderOutline(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, m == selected ? AetherScreen.ACCENT : 0x80FFFFFF);
			if (m == selected) g.fill(b[0] + b[2] - HANDLE / 2, b[1] + b[3] - HANDLE / 2, b[0] + b[2] + HANDLE / 2, b[1] + b[3] + HANDLE / 2, AetherScreen.ACCENT);
		}
		String hint = selected == null ? "Drag a mod to move it" : selected.name + ": drag the corner to resize";
		g.drawString(font, hint, (width - font.width(hint)) / 2, height / 2 - 30, 0xFFFFFFFF, true);
		bar(g, "Done", width / 2 - 62);
		bar(g, "Reset all", width / 2 + 2);
	}

	private void bar(GuiGraphics g, String label, int x) {
		g.fill(x, height / 2 - 16, x + 60, height / 2, AetherScreen.ACCENT);
		g.drawString(font, label, x + (60 - font.width(label)) / 2, height / 2 - 12, 0xFFFFFFFF, false);
	}

	private boolean onBar(double x, double y, int left) {
		return x >= left && x < left + 60 && y >= height / 2 - 16 && y < height / 2;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = event.x(), y = event.y();
		int[] b = selected == null ? null : boxes.get(selected);
		if (b != null && Math.abs(x - b[0] - b[2]) <= HANDLE && Math.abs(y - b[1] - b[3]) <= HANDLE) {
			resizing = true;
			return true;
		}
		if (onBar(x, y, width / 2 - 62)) {
			onClose();
			return true;
		}
		if (onBar(x, y, width / 2 + 2)) {
			AetherClient.MODULES.all().forEach(m -> {
				if (m.hud != null) m.hud.reset();
			});
			selected = null;
			return true;
		}
		selected = null;
		for (var e : boxes.entrySet()) {
			Module m = e.getKey();
			int[] size = Hud.size(m.id);
			if (m.hud.contains(x, y, width, height, size[0], size[1], TOUCH)) {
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
		else if (moving) selected.hud.dragTo(event.x() - grabX, event.y() - grabY, width, height, size[0], size[1], 5);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		moving = resizing = false;
		return true;
	}

	@Override
	public void onClose() {
		AetherClient.save();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
