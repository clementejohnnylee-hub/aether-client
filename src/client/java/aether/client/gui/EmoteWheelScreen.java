package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Emotes;
import aether.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** A round menu of emotes: tap a slice to play it, tap the middle to close. */
public final class EmoteWheelScreen extends AetherScreen {
	private static final String[] SLICES = {"wave", "dance", "cheer", "stop"};
	private static final int OUTER = 84, INNER = 28;

	public EmoteWheelScreen() {
		super("Emotes", null);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x40000000);
	}

	@Override
	void frame(GuiGraphics g, int mouseX, int mouseY) {
	}

	/** The slice at a point, clockwise from the top, or -1 outside the ring. */
	private int slice(double x, double y) {
		double dx = x - width / 2.0, dy = y - height / 2.0, d = Math.hypot(dx, dy);
		if (d < INNER || d > OUTER) return -1;
		double turn = (Math.atan2(dx, -dy) / (Math.PI * 2) + 1 + 0.5 / SLICES.length) % 1;
		return (int) (turn * SLICES.length);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int cx = width / 2, cy = height / 2, px = (int) (OUTER * 2 * minecraft.getWindow().getGuiScale());
		int hovered = slice(mouseX, mouseY);
		for (int i = 0; i < SLICES.length; i++) {
			int index = i;
			Identifier id = Ui.image("wheel" + i + "-" + px, px, px, 3, (x, y) -> {
				double dx = x - px / 2.0, dy = y - px / 2.0, d = Math.hypot(dx, dy) / (px / 2.0);
				if (d > 1 || d < (double) INNER / OUTER) return 0;
				double turn = (Math.atan2(dx, -dy) / (Math.PI * 2) + 1 + 0.5 / SLICES.length) % 1;
				double part = turn * SLICES.length;
				// A thin gap between slices.
				return (int) part == index && part - index > 0.015 && part - index < 0.985 ? 0xFFFFFFFF : 0;
			});
			g.blit(RenderPipelines.GUI_TEXTURED, id, cx - OUTER, cy - OUTER, 0f, 0f, OUTER * 2, OUTER * 2, px, px, px, px,
					i == hovered ? 0xE05A5C66 : 0xD0161618);
			double a = i * Math.PI * 2 / SLICES.length;
			int r = (OUTER + INNER) / 2;
			String name = SLICES[i];
			Ui.center(g, Character.toUpperCase(name.charAt(0)) + name.substring(1), cx + (int) Math.round(Math.sin(a) * r),
					cy - (int) Math.round(Math.cos(a) * r) - 4, Ui.WHITE);
			// Also a clickable area, centred on the label.
			zone("wheel:" + name, cx + (int) Math.round(Math.sin(a) * r) - 14, cy - (int) Math.round(Math.cos(a) * r) - 9, 28, 18, () -> {
			});
		}
		Icons.draw(g, Icons.Icon.CLOSE, cx, cy, 12, Ui.WHITE);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		int i = slice(event.x(), event.y());
		if (i >= 0 && !SLICES[i].equals("stop")) {
			AetherClient.emote(SLICES[i]);
		} else if (i >= 0) {
			Emotes.play("stop");
		}
		onClose();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (AetherClient.emoteKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}
}
