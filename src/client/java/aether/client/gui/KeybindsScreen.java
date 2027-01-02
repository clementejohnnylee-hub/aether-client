package aether.client.gui;

import aether.client.Ui;
import aether.client.AetherClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

import java.util.Arrays;

/** Rebinds Aether's keys and warns when a key is already in use. */
public final class KeybindsScreen extends AetherScreen {
	private KeyMapping waiting;

	public KeybindsScreen(Screen parent) {
		super("Keybinds", parent);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		int from = top + 28, to = top + panelH - 40;
		KeyMapping[] keys = {AetherClient.menuKey, AetherClient.zoomKey, AetherClient.emoteKey, AetherClient.lookKey, AetherClient.snapKey, AetherClient.watchKey, AetherClient.waypointKey, AetherClient.textKey};
		String[] names = {"Open Mods Menu", "Zoom", "Emote Wheel", "Freelook", "Snaplook", "Stopwatch", "Add Waypoint", "Auto Text"};
		maxScroll = Math.max(0, keys.length * (ROW + 8) - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		for (int i = 0; i < keys.length; i++) {
			KeyMapping k = keys[i];
			Ui.text(g, names[i], left + 8, y + 4, 0xFFFFFFFF, false);
			String label = k == waiting ? "Press a key..." : k.getTranslatedKeyMessage().getString();
			button(g, "key:" + i, label, left + panelW - 112, y, 106, k == waiting ? aether.client.Theme.accent() : CARD, mouseX, mouseY, () -> waiting = k);
			boolean clash = !k.isUnbound() && Arrays.stream(minecraft.options.keyMappings).anyMatch(other -> other != k && other.same(k));
			if (clash) Ui.text(g, "Also used by another control", left + 8, y + 15, 0xFFFF8080, false);
			y += ROW + 8;
		}
		unclip(g);
		Ui.text(g, "Tap a key button, then press the new key.", left + 100, top + panelH - 29, 0xFFB9B9D0, false);
		button(g, "defaults", "Reset keys", left + 6, top + panelH - 34, 90, CARD, mouseX, mouseY, () -> {
			for (KeyMapping k : keys) bind(k, k.getDefaultKey());
		});
	}

	private void bind(KeyMapping mapping, InputConstants.Key key) {
		mapping.setKey(key);
		KeyMapping.resetMapping();
		minecraft.options.save();
		waiting = null;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (waiting == null) return super.keyPressed(event);
		// Escape cancels instead of being bound.
		if (event.isEscape()) waiting = null;
		else bind(waiting, InputConstants.getKey(event));
		return true;
	}
}
