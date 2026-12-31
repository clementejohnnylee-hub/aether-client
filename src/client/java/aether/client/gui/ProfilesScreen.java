package aether.client.gui;

import aether.client.AetherClient;
import aether.core.ProfileStore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

/** Save the current setup under a name, load it again, or share it as a code. */
public final class ProfilesScreen extends AetherScreen {
	private EditBox name;
	private List<String> names = List.of();

	public ProfilesScreen(Screen parent) {
		super("Profiles", parent);
	}

	@Override
	protected void init() {
		super.init();
		name = new EditBox(font, left + 8, top + 28, panelW - 76, 16, Component.literal("Profile name"));
		name.setHint(Component.literal("New profile name"));
		name.setMaxLength(24);
		addRenderableWidget(name);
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
		String n = name.getValue().strip();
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
		zone("name", name.getX(), name.getY(), name.getWidth(), name.getHeight(), () -> setFocused(name));
		button(g, "save", "Save", left + panelW - 62, top + 28, 56, ON, mouseX, mouseY, this::save);
		int from = top + 50, to = top + panelH - 40;
		maxScroll = Math.max(0, names.size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		for (String n : names) {
			g.drawString(font, n, left + 8, y + 4, 0xFFFFFFFF, false);
			button(g, "load:" + n, "Load", left + panelW - 102, y, 46, ACCENT, mouseX, mouseY, () -> {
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
}
