package aether.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Smooth drawing. Shapes are generated at the exact number of screen pixels they cover, with soft
 * edges, so nothing shows the blocky steps of the normal GUI scale.
 */
public final class Ui {
	public static final int WHITE = 0xFFFFFFFF, MUTED = 0xFF9FA0A9, PANEL = 0xEE0F1013, CARD = 0xFF1D1E23,
			CARD_HOVER = 0xFF2C2D34, OFF = 0xFF41424B;
	public static int accent() {
		return 0xFFFFFFFF;
	}

	public static int alpha(int color, int alpha) {
		return color & 0x00FFFFFF | alpha << 24;
	}

	/** A night sky with a soft glow in the theme colour and twinkling stars. */
	public static void sky(GuiGraphics g, int width, int height) {
		g.fill(0, 0, width, height, 0xFF0B0C14);
		g.fillGradient(0, height / 3, width, height, 0x00000000, alpha(Theme.accent(), 0x60));
		long now = System.currentTimeMillis();
		for (int i = 0; i < 70; i++) {
			int x = Math.floorMod(i * 7919, Math.max(1, width)), y = Math.floorMod(i * 104729, Math.max(1, height));
			int bright = (int) (120 + 110 * Math.sin(now / 700.0 + i));
			dot(g, x, y, i % 9 == 0 ? 1.1f : 0.6f, alpha(WHITE, Math.max(20, bright)));
		}
	}

	// ---- text ----

	private static Component styled(String text) {
		int n = Math.max(2, Math.min(4, (int) Minecraft.getInstance().getWindow().getGuiScale()));
		return Component.literal(text).withStyle(Style.EMPTY.withFont(
				new FontDescription.Resource(Identifier.fromNamespaceAndPath("aether", "smooth" + n))));
	}

	private static Font font() {
		return Minecraft.getInstance().font;
	}

	public static int width(String text) {
		return font().width(styled(text));
	}

	public static void text(GuiGraphics g, String text, int x, int y, int color, boolean shadow) {
		g.drawString(font(), styled(text), x, y, color, shadow);
	}

	public static void center(GuiGraphics g, String text, int x, int y, int color) {
		text(g, text, x - width(text) / 2, y, color, false);
	}

	/** Cuts text to fit, ending with two dots. */
	public static String trim(String text, int max) {
		if (width(text) <= max) return text;
		while (!text.isEmpty() && width(text + "..") > max) text = text.substring(0, text.length() - 1);
		return text + "..";
	}

	/** Text drawn at another size, with a little extra room between letters, centred on cx. */
	public static void caps(GuiGraphics g, String text, float cx, float y, float size, int color) {
		float total = -0.8f;
		for (int i = 0; i < text.length(); i++) total += width(text.substring(i, i + 1)) + 0.8f;
		g.pose().pushMatrix();
		g.pose().translate(cx - total * size / 2, y);
		g.pose().scale(size, size);
		float x = 0;
		for (int i = 0; i < text.length(); i++) {
			String letter = text.substring(i, i + 1);
			g.pose().pushMatrix();
			g.pose().translate(x, 0);
			text(g, letter, 0, 0, color, false);
			g.pose().popMatrix();
			x += width(letter) + 0.8f;
		}
		g.pose().popMatrix();
	}

	// ---- shapes ----

	private static final Map<String, Identifier> IMAGES = new HashMap<>();
	private static int images;

	/** Gives the colour of a point; coordinates run from 0 to the image size. */
	public interface Painter {
		int argb(double x, double y);
	}

	/** An image generated once, with every pixel averaged from a few samples to keep edges soft. */
	public static Identifier image(String key, int w, int h, int samples, Painter painter) {
		Identifier id = IMAGES.get(key);
		if (id != null) return id;
		NativeImage image = new NativeImage(w, h, false);
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				int a = 0, r = 0, gr = 0, b = 0;
				for (int i = 0; i < samples; i++) {
					for (int j = 0; j < samples; j++) {
						int c = painter.argb(x + (i + 0.5) / samples, y + (j + 0.5) / samples);
						int ca = c >>> 24;
						a += ca;
						r += (c >> 16 & 255) * ca;
						gr += (c >> 8 & 255) * ca;
						b += (c & 255) * ca;
					}
				}
				image.setPixel(x, y, a == 0 ? 0 : a / (samples * samples) << 24 | r / a << 16 | gr / a << 8 | b / a);
			}
		}
		id = Identifier.fromNamespaceAndPath("aether", "gen/" + images++);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Aether " + key, image));
		IMAGES.put(key, id);
		return id;
	}

	/** Screen pixels per unit under the current transform. */
	private static float density(GuiGraphics g) {
		return Math.max(0.25f, Minecraft.getInstance().getWindow().getGuiScale() * Math.abs(g.pose().m00()));
	}

	/** A rounded rectangle with anti-aliased corners. */
	public static void round(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
		if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
		float k = density(g);
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		int left = Math.round(x * k), top = Math.round(y * k);
		int right = Math.round((x + w) * k), bottom = Math.round((y + h) * k);
		int r = Math.max(0, Math.min(Math.min(Math.round(radius * k), 128), Math.min(right - left, bottom - top) / 2));
		if (r > 0) {
			int d = r * 2;
			Identifier disc = image("disc" + r, d, d, 4, (px, py) -> Math.hypot(px - r, py - r) <= r ? 0xFFFFFFFF : 0);
			corner(g, disc, left, top, 0, 0, r, color);
			corner(g, disc, right - r, top, r, 0, r, color);
			corner(g, disc, left, bottom - r, 0, r, r, color);
			corner(g, disc, right - r, bottom - r, r, r, r, color);
			g.fill(left + r, top, right - r, top + r, color);
			g.fill(left + r, bottom - r, right - r, bottom, color);
		}
		g.fill(left, top + r, right, bottom - r, color);
		g.pose().popMatrix();
	}

	private static void corner(GuiGraphics g, Identifier disc, int x, int y, int u, int v, int r, int color) {
		g.blit(RenderPipelines.GUI_TEXTURED, disc, x, y, (float) u, (float) v, r, r, r * 2, r * 2, color);
	}

	/** A one-line rounded outline, one GUI pixel thinned to stay crisp. */
	public static void ring(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
		if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
		float k = density(g);
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		int left = Math.round(x * k), top = Math.round(y * k);
		int right = Math.round((x + w) * k), bottom = Math.round((y + h) * k);
		int t = Math.max(1, Math.round(k * 0.5f));
		int r = Math.max(0, Math.min(Math.min(Math.round(radius * k), 128), Math.min(right - left, bottom - top) / 2));
		if (r > 0) {
			int d = r * 2;
			Identifier id = image("ring" + r + "-" + t, d, d, 4, (px, py) -> {
				double distance = Math.hypot(px - r, py - r);
				return distance <= r && distance >= r - t ? 0xFFFFFFFF : 0;
			});
			corner(g, id, left, top, 0, 0, r, color);
			corner(g, id, right - r, top, r, 0, r, color);
			corner(g, id, left, bottom - r, 0, r, r, color);
			corner(g, id, right - r, bottom - r, r, r, r, color);
		}
		g.fill(left + r, top, right - r, top + t, color);
		g.fill(left + r, bottom - t, right - r, bottom, color);
		g.fill(left, top + Math.max(r, t), left + t, bottom - Math.max(r, t), color);
		g.fill(right - t, top + Math.max(r, t), right, bottom - Math.max(r, t), color);
		g.pose().popMatrix();
	}

	public static void dot(GuiGraphics g, float cx, float cy, float radius, int color) {
		round(g, cx - radius, cy - radius, radius * 2, radius * 2, radius, color);
	}

	/** The Aether mark: a peaked A whose crossbar is a four point star. */
	private static java.awt.image.BufferedImage mark;

	/** The Aether logo, in its own colours; only the transparency of the given colour is used. */
	public static void logo(GuiGraphics g, float cx, float cy, float size, int color) {
		int px = Math.max(16, Math.round(size * density(g)));
		Identifier id = image("logo" + px, px, px, 4, (x, y) -> sample(x / px, y / px));
		g.pose().pushMatrix();
		g.pose().translate(cx - size / 2, cy - size / 2);
		g.pose().scale(size / px, size / px);
		g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0f, 0f, px, px, px, px, color | 0x00FFFFFF);
		g.pose().popMatrix();
	}

	private static int sample(double u, double v) {
		if (mark == null) {
			// Read from the jar, as resources are not loaded yet on the loading screen.
			try (java.io.InputStream in = Ui.class.getResourceAsStream("/assets/aether/textures/logo.png")) {
				mark = javax.imageio.ImageIO.read(in);
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
		}
		return mark.getRGB(Math.min(mark.getWidth() - 1, (int) (u * mark.getWidth())), Math.min(mark.getHeight() - 1, (int) (v * mark.getHeight())));
	}

	// ---- animation ----

	private static final Map<String, float[]> VALUES = new HashMap<>();
	private static final Map<String, Long> TIMES = new HashMap<>();

	/** Glides the value stored under key towards target, at the same speed on any frame rate. */
	public static float toward(String key, float target) {
		long now = System.nanoTime();
		float[] value = VALUES.computeIfAbsent(key, k -> new float[] {target});
		float seconds = Math.min(0.1f, (now - TIMES.getOrDefault(key, now)) / 1.0e9f);
		TIMES.put(key, now);
		value[0] += (target - value[0]) * (1 - (float) Math.exp(-14 * seconds));
		if (Math.abs(target - value[0]) < 0.005f) value[0] = target;
		return value[0];
	}

	public static int mix(int from, int to, float t) {
		t = Math.max(0, Math.min(1, t));
		int out = 0;
		for (int shift = 0; shift <= 24; shift += 8) {
			int a = from >>> shift & 255, b = to >>> shift & 255;
			out |= Math.round(a + (b - a) * t) << shift;
		}
		return out;
	}
}
