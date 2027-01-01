package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Tweaks;
import aether.client.Ui;
import aether.core.Waypoints;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.io.IOException;
import java.util.List;

/** The places saved in this world. */
public final class WaypointsScreen extends AetherScreen {
	public WaypointsScreen(Screen parent) {
		super("Waypoints", parent);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		if (minecraft.level == null) {
			Ui.center(g, "Join a world to see its waypoints", left + panelW / 2, top + panelH / 2, Ui.MUTED);
			return;
		}
		List<Waypoints.Point> points = AetherClient.waypoints.in(Tweaks.world(minecraft), Tweaks.dimension(minecraft));
		int from = top + 28, to = top + panelH - 28;
		maxScroll = Math.max(0, points.size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll, index = 0;
		for (Waypoints.Point p : points) {
			Ui.text(g, p.name() + "   " + p.x() + " " + p.y() + " " + p.z(), left + 8, y + 4, Ui.WHITE, false);
			button(g, "forget:" + index++, "Delete", left + panelW - 52, y, 46, OFF, mouseX, mouseY, () -> {
				try {
					AetherClient.waypoints.remove(p);
				} catch (IOException e) {
					status = "Could not delete it";
				}
			});
			y += ROW;
		}
		unclip(g);
		if (points.isEmpty()) Ui.center(g, "Nothing saved yet", left + panelW / 2, from + 20, Ui.MUTED);
		button(g, "add-point", "Add here", left + 6, top + panelH - 22, 80, ON, mouseX, mouseY, () -> {
			if (AetherClient.module("waypoints").enabled) Tweaks.addWaypoint(minecraft);
			else status = "Turn the Waypoints mod on first";
		});
	}
}
