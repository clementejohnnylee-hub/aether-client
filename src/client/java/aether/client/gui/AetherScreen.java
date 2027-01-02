package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Ui;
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
	static final int PANEL = 0xEE0F1013, CARD = 0xFF1D1E23, ON = 0xFF2A9459, OFF = 0xFF41424B;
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

	/** Phone launchers do not open a keyboard when a box is tapped, so the screens bring their own. */
	private boolean keyboard, shift;
	private static final String[] KEYS = {"1234567890", "qwertyuiop", "asdfghjkl-", "zxcvbnm_"};
	private static final int KEY_H = 17, KEYBOARD_H = (KEYS.length + 1) * KEY_H + 6;

	/** Text from the on-screen keyboard or a real one. */
	void type(String text) {
	}

	void erase() {
	}

	/** The Done key, or Enter. */
	void done() {
	}

	/** Makes an area open the keyboard when tapped. */
	void field(String id, int x, int y, int w, int h) {
		zone(id, x, y, w, h, () -> keyboard = true);
	}

	boolean typing() {
		return keyboard;
	}

	private void keys(GuiGraphics g, int mouseX, int mouseY) {
		g.nextStratum();
		int w = Math.min(320, width - 8), x = (width - w) / 2, y = height - KEYBOARD_H;
		Ui.round(g, x - 3, y, w + 6, KEYBOARD_H, 5, 0xFF0F1013);
		// Nothing under the keyboard can be pressed through it.
		zone("kb:back", x - 3, y, w + 6, KEYBOARD_H, () -> {
		});
		float step = w / 10f;
		for (int row = 0; row < KEYS.length; row++) {
			String keys = KEYS[row];
			float from = x + (10 - keys.length()) * step / 2;
			for (int i = 0; i < keys.length(); i++) {
				String key = String.valueOf(keys.charAt(i));
				String label = shift ? key.toUpperCase(java.util.Locale.ROOT) : key;
				key(g, "kb:" + key, label, Math.round(from + i * step), y + 3 + row * KEY_H, Math.round(step) - 2, mouseX, mouseY, () -> {
					type(label);
					shift = false;
				});
			}
		}
		int last = y + 3 + KEYS.length * KEY_H, quarter = w / 4;
		key(g, "kb:shift", shift ? "SHIFT ON" : "Shift", x, last, quarter - 2, mouseX, mouseY, () -> shift = !shift);
		key(g, "kb:space", "Space", x + quarter, last, quarter - 2, mouseX, mouseY, () -> type(" "));
		key(g, "kb:erase", "Delete", x + quarter * 2, last, quarter - 2, mouseX, mouseY, this::erase);
		key(g, "kb:done", "Done", x + quarter * 3, last, w - quarter * 3, mouseX, mouseY, () -> {
			keyboard = false;
			done();
		});
	}

	private void key(GuiGraphics g, String id, String label, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
		Ui.round(g, x, y, w, KEY_H - 2, 3, over(mouseX, mouseY, x, y, w, KEY_H - 2) ? 0xFF6A6B74 : 0xFF2C2D34);
		Ui.center(g, label, x + w / 2, y + 3, Ui.WHITE);
		zone(id, x, y, w, KEY_H - 2, action);
	}

	@Override
	public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
		type(event.codepointAsString());
		return true;
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE) {
			erase();
			return true;
		}
		if (keyboard && event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) {
			keyboard = false;
			done();
			return true;
		}
		return super.keyPressed(event);
	}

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
		frame(g, mouseX, mouseY);
		draw(g, mouseX, mouseY);
		if (keyboard) {
			// Room to scroll the end of a list up from behind the keyboard.
			if (maxScroll > 0) maxScroll += KEYBOARD_H;
			keys(g, mouseX, mouseY);
		}
		if (!status.isEmpty() && !keyboard) Ui.text(g, status, left + 8, top + panelH - 12, Ui.MUTED, false);
		super.render(g, mouseX, mouseY, partialTick);
	}

	/** The panel, its title and the close button. */
	void frame(GuiGraphics g, int mouseX, int mouseY) {
		panel(g);
		Ui.text(g, title.getString(), left + 10, top + 8, Ui.WHITE, false);
		iconButton(g, "back", Icons.Icon.CLOSE, left + panelW - 23, top + 5, mouseX, mouseY, this::onClose);
	}

	void panel(GuiGraphics g) {
		Ui.round(g, left - 1, top - 1, panelW + 2, panelH + 2, 5, 0x30FFFFFF);
		Ui.round(g, left, top, panelW, panelH, 4, 0xE8141416);
	}

	void iconButton(GuiGraphics g, String id, Icons.Icon icon, int x, int y, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("icon" + id, over(mouseX, mouseY, x, y, 17, 16) ? 1 : 0);
		Ui.round(g, x, y, 17, 16, 4, Ui.mix(0x20FFFFFF, 0x50FFFFFF, lit));
		Ui.ring(g, x, y, 17, 16, 4, 0x2AFFFFFF);
		Icons.draw(g, icon, x + 8, y + 8, 9, Ui.WHITE);
		zone(id, x, y, 17, 16, action);
	}

	static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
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
		float lit = Ui.toward(getClass().getSimpleName() + id, over(mouseX, mouseY, x, y, w, 16) ? 1 : 0);
		Ui.round(g, x, y, w, 16, 3, Ui.mix(color, 0xFF6A6B74, lit * 0.45f));
		Ui.center(g, label, x + w / 2, y + 4, Ui.WHITE);
		zone(id, x, y, w, 16, action);
	}

	boolean onZone(double x, double y) {
		return at(x, y) != null;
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
		else if (maxScroll > 0 && travelled > 8) scroll -= dy;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		Zone up = at(event.x(), event.y());
		if (held != null && held.click != null && up != null && up.id.equals(held.id) && travelled <= 8) held.click.run();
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
