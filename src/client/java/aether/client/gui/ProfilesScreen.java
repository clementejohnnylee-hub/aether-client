package aether.client.gui;

import aether.client.Ui;
import aether.client.AetherClient;
import aether.core.ProfileStore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screens.Screen;

import java.io.IOException;
import java.util.List;

/** Save the current setup under a name, load it again, or share it as a code. */
public final class ProfilesScreen extends AetherScreen {
	private String name = "";
	private List<String> names = List.of();

	public ProfilesScreen(Screen parent) {
		super("Profiles", parent);
	}

	@Override
	protected void init() {
		super.init();
		refresh();
	}

	private void refresh() {
		try {
			names = AetherClient.profiles.list().stream().filter(n -> !n.equals(AetherClient.CURRENT)).toList();
		} catch (IOException e) {
			status = "Could not read profiles";
		}
	}

	private void save() {
		String n = name.strip();
		if (n.equalsIgnoreCase(AetherClient.CURRENT)) {
			status = "That name is reserved";
			return;
		}
		try {
			AetherClient.profiles.save(n, AetherClient.MODULES);
			status = "Saved " + n;
		} catch (IOException | IllegalArgumentException e) {
			status = e.getMessage();
		}
		refresh();
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, left + 8, top + 28, panelW - 76, 16, 5, 0x26FFFFFF);
		Ui.text(g, name.isEmpty() ? "Type a new profile name" : name + "_", left + 14, top + 32, name.isEmpty() ? Ui.MUTED : Ui.WHITE, false);
		button(g, "save", "Save", left + panelW - 62, top + 28, 56, ON, mouseX, mouseY, this::save);
		int from = top + 50, to = top + panelH - 40;
		maxScroll = Math.max(0, names.size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		for (String n : names) {
			Ui.text(g, n, left + 8, y + 4, 0xFFFFFFFF, false);
			button(g, "load:" + n, "Load", left + panelW - 102, y, 46, aether.client.Theme.accent(), mouseX, mouseY, () -> {
				status = AetherClient.profiles.load(n, AetherClient.MODULES) ? "Loaded " + n : "That profile is damaged";
				AetherClient.save();
			});
			button(g, "delete:" + n, "Delete", left + panelW - 52, y, 46, OFF, mouseX, mouseY, () -> {
				try {
					AetherClient.profiles.delete(n);
					status = "Deleted " + n;
				} catch (IOException e) {
					status = "Could not delete " + n;
				}
				refresh();
			});
			y += ROW;
		}
		unclip(g);
		button(g, "copy", "Copy share code", left + 6, top + panelH - 34, panelW / 2 - 8, CARD, mouseX, mouseY, () -> {
			minecraft.keyboardHandler.setClipboard(ProfileStore.export(AetherClient.MODULES));
			status = "Share code copied";
		});
		button(g, "paste", "Import from clipboard", left + panelW / 2 + 2, top + panelH - 34, panelW / 2 - 8, CARD, mouseX, mouseY, () -> {
			try {
				ProfileStore.importCode(minecraft.keyboardHandler.getClipboard(), AetherClient.MODULES);
				AetherClient.save();
				status = "Profile imported";
			} catch (IllegalArgumentException e) {
				status = "No valid Aether code on the clipboard";
			}
		});
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		String typed = event.codepointAsString();
		if (name.length() < 24 && typed.matches("[A-Za-z0-9 _-]")) name += typed;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !name.isEmpty()) {
			name = name.substring(0, name.length() - 1);
			return true;
		}
		return super.keyPressed(event);
	}
}
