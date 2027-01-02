package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Session;
import aether.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;

/** Pick who to play as: the launcher's account or a saved offline name. */
public final class AccountsScreen extends AetherScreen {
	private String name = "";

	public AccountsScreen(Screen parent) {
		super("Accounts", parent);
	}

	private void add() {
		try {
			AetherClient.accounts.add(name);
			status = "Added " + name;
			name = "";
		} catch (IOException | IllegalArgumentException e) {
			status = e.getMessage();
		}
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, left + 8, top + 28, panelW - 76, 16, 3, 0x26FFFFFF);
		Ui.text(g, name.isEmpty() ? "Type an offline name" : name + "_", left + 14, top + 32, name.isEmpty() ? Ui.MUTED : Ui.WHITE, false);
		button(g, "add", "Add", left + panelW - 62, top + 28, 56, ON, mouseX, mouseY, this::add);

		boolean launcher = Session.isLauncher(minecraft);
		Ui.text(g, Session.launcherName(minecraft) + " (launcher account)", left + 8, top + 54, Ui.WHITE, false);
		button(g, "use-launcher", launcher ? "In use" : "Use", left + panelW - 102, top + 50, 46, launcher ? ON : aether.client.Theme.accent(), mouseX, mouseY, () -> {
			Session.useLauncher(minecraft);
			status = "Playing as " + minecraft.getUser().getName();
		});

		int from = top + 72, to = top + panelH - 30;
		maxScroll = Math.max(0, AetherClient.accounts.names().size() * ROW - (to - from));
		clip(g, from, to);
		int y = from - (int) scroll;
		for (String n : AetherClient.accounts.names()) {
			boolean used = !launcher && minecraft.getUser().getName().equals(n);
			Ui.text(g, n, left + 8, y + 4, Ui.WHITE, false);
			button(g, "use:" + n, used ? "In use" : "Use", left + panelW - 102, y, 46, used ? ON : aether.client.Theme.accent(), mouseX, mouseY, () -> {
				Session.useOffline(minecraft, n);
				status = "Playing as " + n;
			});
			button(g, "remove:" + n, "Remove", left + panelW - 52, y, 46, OFF, mouseX, mouseY, () -> {
				try {
					if (used) Session.useLauncher(minecraft);
					AetherClient.accounts.remove(n);
					status = "Removed " + n;
				} catch (IOException e) {
					status = "Could not remove " + n;
				}
			});
			y += ROW;
		}
		unclip(g);
		Ui.text(g, "Offline names only work offline and on offline-mode servers.", left + 8, top + panelH - 24, Ui.MUTED, false);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		String typed = event.codepointAsString();
		if (name.length() < 16 && typed.matches("[A-Za-z0-9_]")) name += typed;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !name.isEmpty()) {
			name = name.substring(0, name.length() - 1);
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_ENTER) {
			add();
			return true;
		}
		return super.keyPressed(event);
	}
}
