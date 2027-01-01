package aether.client.gui;

import aether.client.Ui;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Your screenshots, newest first: look at one, step through them or delete it. */
public final class ScreenshotsScreen extends AetherScreen {
	private static final Identifier PICTURE = Identifier.fromNamespaceAndPath("aether", "screenshot");
	private List<Path> files = List.of();
	private Path shown;
	private int index, imageW, imageH;

	public ScreenshotsScreen(Screen parent) {
		super("Screenshots", parent);
	}

	@Override
	protected void init() {
		super.init();
		refresh();
	}

	private void refresh() {
		Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve("screenshots");
		try (Stream<Path> list = Files.list(folder)) {
			files = list.filter(p -> p.toString().endsWith(".png")).sorted(Comparator.comparing(Path::getFileName).reversed()).toList();
		} catch (IOException e) {
			files = List.of();
		}
		index = Math.max(0, Math.min(index, files.size() - 1));
	}

	public int count() {
		return files.size();
	}

	private void load(Path file) {
		shown = file;
		imageW = 0;
		try (InputStream in = Files.newInputStream(file)) {
			NativeImage image = NativeImage.read(in);
			imageW = image.getWidth();
			imageH = image.getHeight();
			minecraft.getTextureManager().register(PICTURE, new DynamicTexture(() -> "Aether screenshot", image));
		} catch (IOException e) {
			status = "Could not open it";
		}
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		if (files.isEmpty()) {
			Ui.center(g, "No screenshots yet", left + panelW / 2, top + panelH / 2, Ui.MUTED);
			return;
		}
		Path file = files.get(index);
		if (!file.equals(shown)) load(file);
		int boxW = panelW - 16, boxH = panelH - 72;
		if (imageW > 0) {
			float scale = Math.min(boxW / (float) imageW, boxH / (float) imageH);
			int w = (int) (imageW * scale), h = (int) (imageH * scale);
			g.blit(RenderPipelines.GUI_TEXTURED, PICTURE, left + (panelW - w) / 2, top + 28 + (boxH - h) / 2, 0f, 0f, w, h, imageW, imageH, imageW, imageH);
		}
		Ui.center(g, (index + 1) + " / " + files.size() + "   " + file.getFileName(), left + panelW / 2, top + panelH - 38, Ui.MUTED);
		int y = top + panelH - 24;
		button(g, "newer", "Newer", left + 6, y, 60, CARD, mouseX, mouseY, () -> index = Math.max(0, index - 1));
		button(g, "older", "Older", left + 70, y, 60, CARD, mouseX, mouseY, () -> index = Math.min(files.size() - 1, index + 1));
		button(g, "delete-shot", "Delete", left + panelW - 66, y, 60, OFF, mouseX, mouseY, () -> {
			try {
				Files.delete(file);
			} catch (IOException e) {
				status = "Could not delete it";
			}
			shown = null;
			refresh();
		});
	}

	@Override
	public void removed() {
		minecraft.getTextureManager().release(PICTURE);
		shown = null;
		super.removed();
	}
}
