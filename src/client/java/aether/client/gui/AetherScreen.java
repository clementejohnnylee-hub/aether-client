package aether.client.gui;

import aether.client.AetherClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

/**
 * Shared touch-first widgets. Buttons act on release, so dragging a list with a finger
 * never presses anything, and the panel is sized to the screen it is on.
 */
public abstract class AetherScreen extends Screen {
	static final int ACCENT = 0xFF7C5CFF, PANEL = 0xF0121220, CARD = 0xFF1F1F33, ON = 0xFF2E9E62, OFF = 0xFF55556A;
	static final int ROW = 22;

	private record Zone(String id, int x, int y, int w, int h, Runnable click, DoubleConsumer press) {
	}

	private final List<Zone> zones = new ArrayList<>();
	final Screen parent;
	int left, top, panelW, panelH;
	private int clipTop, clipBottom = Integer.MAX_VALUE;
	double scroll;
	int maxScroll;
	private Zone held;
	private double travelled;
	/** A short message such as "Code copied", shown along the bottom. */
	String status = "";

	AetherScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	@Override
	protected void init() {
		panelW = Math.min(420, width - 8);
		panelH = Math.min(260, height - 8);
		left = (width - panelW) / 2;
		top = (height - panelH) / 2;
	}

	abstract void draw(GuiGraphics g, int mouseX, int mouseY);

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		zones.clear();
		scroll = Math.clamp(scroll, 0, maxScroll);
		g.fill(left, top, left + panelW, top + panelH, PANEL);
		g.fill(left, top, left + panelW, top + 2, ACCENT);
		g.drawString(font, title, left + 8, top + 10, 0xFFFFFFFF, true);
		button(g, "back", "Back", left + panelW - 48, top + 5, 42, OFF, mouseX, mouseY, this::onClose);
		draw(g, mouseX, mouseY);
		if (!status.isEmpty()) g.drawString(font, status, left + 8, top + panelH - 12, 0xFFB9B9D0, false);
		super.render(g, mouseX, mouseY, partialTick);
	}

	void clip(GuiGraphics g, int from, int to) {
		clipTop = from;
		clipBottom = to;
		g.enableScissor(left, from, left + panelW, to);
	}

	void unclip(GuiGraphics g) {
		g.disableScissor();
		clipTop = 0;
		clipBottom = Integer.MAX_VALUE;
	}

	private void add(String id, int x, int y, int w, int h, Runnable click, DoubleConsumer press) {
		int from = Math.max(y, clipTop), to = Math.min(y + h, clipBottom);
		if (to > from) zones.add(new Zone(id, x, from, w, to - from, click, press));
	}

	void zone(String id, int x, int y, int w, int h, Runnable click) {
		add(id, x, y, w, h, click, null);
	}

	/** Reacts while touched and dragged; the value is the position along the width, 0 to 1. */
	void slide(String id, int x, int y, int w, int h, DoubleConsumer action) {
		add(id, x, y, w, h, null, at -> action.accept(Math.clamp((at - x) / w, 0.0, 1.0)));
	}

	void button(GuiGraphics g, String id, String label, int x, int y, int w, int color, int mouseX, int mouseY, Runnable action) {
		g.fill(x, y, x + w, y + 16, color);
		if (mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 16) g.fill(x, y, x + w, y + 16, 0x30FFFFFF);
		g.drawString(font, label, x + (w - font.width(label)) / 2, y + 4, 0xFFFFFFFF, false);
		zone(id, x, y, w, 16, action);
	}

	void clearZones() {
		zones.clear();
	}

	/** Centre of a clickable area in GUI coordinates, or null if it is not shown. */
	public double[] centre(String id) {
		for (Zone z : zones) {
			if (z.id.equals(id)) return new double[] {z.x + z.w / 2.0, z.y + z.h / 2.0};
		}
		return null;
	}

	private Zone at(double x, double y) {
		for (int i = zones.size() - 1; i >= 0; i--) {
			Zone z = zones.get(i);
			if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) return z;
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		held = at(event.x(), event.y());
		travelled = 0;
		if (held != null && held.press != null) held.press.accept(event.x());
		super.mouseClicked(event, doubleClick);
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		travelled += Math.abs(dy);
		if (held != null && held.press != null) held.press.accept(event.x());
		else if (maxScroll > 0 && travelled > 4) scroll -= dy;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		Zone up = at(event.x(), event.y());
		if (held != null && held.click != null && up != null && up.id.equals(held.id) && travelled <= 4) held.click.run();
		held = null;
		super.mouseReleased(event);
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		scroll -= scrollY * ROW;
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
