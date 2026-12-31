package aether.client;

import aether.core.HudBox;
import aether.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Draws the on-screen mods. Each one is measured as it is drawn, for the editor. */
public final class Hud {
	private static final Map<String, int[]> SIZES = new HashMap<>();
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int BACK = 0x90101018;

	static void render(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui || mc.debugEntries.isOverlayVisible()) return;
		if (mc.screen instanceof aether.client.gui.HudEditorScreen) return;
		for (Module m : AetherClient.MODULES.all()) {
			if (m.enabled && m.hud != null) draw(g, m, false);
		}
	}

	/** Draws one mod and returns its box {x, y, width, height}, or null if there was nothing to show. */
	public static int[] draw(GuiGraphics g, Module m, boolean preview) {
		int[] size = SIZES.getOrDefault(m.id, new int[] {60, 14});
		HudBox box = m.hud;
		int x = box.x(g.guiWidth(), size[0]), y = box.y(g.guiHeight(), size[1]);
		g.pose().pushMatrix();
		g.pose().translate((float) x, (float) y);
		g.pose().scale((float) box.scale, (float) box.scale);
		int[] drawn = paint(g, m, preview);
		g.pose().popMatrix();
		if (drawn == null) return null;
		SIZES.put(m.id, drawn);
		return new int[] {x, y, (int) Math.round(drawn[0] * box.scale), (int) Math.round(drawn[1] * box.scale)};
	}

	/** Unscaled size as last drawn. */
	public static int[] size(String id) {
		return SIZES.getOrDefault(id, new int[] {60, 14}).clone();
	}

	private static int[] paint(GuiGraphics g, Module m, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		var player = mc.player;
		long now = System.currentTimeMillis();
		switch (m.id) {
			case "fps" -> {
				return text(g, m.setting("color").argb(), m.setting("bg").on(), mc.getFps() + " FPS");
			}
			case "cps" -> {
				String s = AetherClient.LEFT.cps(now) + (m.setting("right").on() ? " | " + AetherClient.RIGHT.cps(now) : "") + " CPS";
				return text(g, m.setting("color").argb(), true, s);
			}
			case "ping" -> {
				PlayerInfo info = player == null || mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
				return text(g, m.setting("color").argb(), true, (info == null ? 0 : info.getLatency()) + " ms");
			}
			case "coords" -> {
				int decimals = (int) Math.round(m.setting("decimals").number());
				String xyz = player == null ? "0 64 0" : String.format(Locale.ROOT, "%." + decimals + "f %." + decimals + "f %." + decimals + "f",
						player.getX(), player.getY(), player.getZ());
				List<String> lines = new ArrayList<>(List.of("XYZ " + xyz));
				if (m.setting("facing").on()) lines.add("Facing " + (player == null ? "north" : player.getDirection().getName()));
				return text(g, 0xFFFFFFFF, true, lines.toArray(String[]::new));
			}
			case "sprint" -> {
				if (!m.setting("label").on()) return preview ? text(g, 0x80FFFFFF, true, "Sprint label off") : null;
				String state = player != null && player.isSprinting() ? "Sprinting" : mc.options.keySprint.isDown() ? "Sprint toggled" : "Walking";
				return text(g, 0xFFFFFFFF, true, "[" + state + "]");
			}
			case "keystrokes" -> {
				return keystrokes(g, m);
			}
			case "armor" -> {
				return armor(g, m, preview);
			}
			case "potions" -> {
				List<String> lines = new ArrayList<>();
				if (player != null) {
					float rate = mc.level.tickRateManager().tickrate();
					for (MobEffectInstance effect : player.getActiveEffects()) {
						String s = effect.getEffect().value().getDisplayName().getString();
						if (effect.getAmplifier() > 0) s += " " + (effect.getAmplifier() + 1);
						if (m.setting("time").on()) s += "  " + MobEffectUtil.formatDuration(effect, 1, rate).getString();
						lines.add(s);
					}
				}
				if (lines.isEmpty() && preview) lines.add("Speed  1:30");
				return lines.isEmpty() ? null : text(g, 0xFFFFFFFF, true, lines.toArray(String[]::new));
			}
			default -> {
				return null;
			}
		}
	}

	private static int[] text(GuiGraphics g, int color, boolean background, String... lines) {
		var font = Minecraft.getInstance().font;
		int w = 0;
		for (String s : lines) w = Math.max(w, font.width(s));
		w += 8;
		int h = lines.length * 10 + 4;
		if (background) g.fill(0, 0, w, h, BACK);
		for (int i = 0; i < lines.length; i++) g.drawString(font, lines[i], 4, 3 + i * 10, color, true);
		return new int[] {w, h};
	}

	private static void key(GuiGraphics g, Module m, String label, boolean down, int x, int y, int w, int h) {
		var font = Minecraft.getInstance().font;
		g.fill(x, y, x + w, y + h, down ? m.setting("pressed").argb() : BACK);
		g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
	}

	private static int[] keystrokes(GuiGraphics g, Module m) {
		var o = Minecraft.getInstance().options;
		key(g, m, "W", o.keyUp.isDown(), 23, 0, 22, 22);
		key(g, m, "A", o.keyLeft.isDown(), 0, 23, 22, 22);
		key(g, m, "S", o.keyDown.isDown(), 23, 23, 22, 22);
		key(g, m, "D", o.keyRight.isDown(), 46, 23, 22, 22);
		int y = 46;
		if (m.setting("mouse").on()) {
			key(g, m, "LMB", o.keyAttack.isDown(), 0, y, 33, 18);
			key(g, m, "RMB", o.keyUse.isDown(), 35, y, 33, 18);
			y += 19;
		}
		if (m.setting("space").on()) {
			key(g, m, "---", o.keyJump.isDown(), 0, y, 68, 12);
			y += 13;
		}
		return new int[] {68, y - 1};
	}

	private static int[] armor(GuiGraphics g, Module m, boolean preview) {
		var player = Minecraft.getInstance().player;
		var font = Minecraft.getInstance().font;
		int row = 0, width = 18;
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = player == null ? ItemStack.EMPTY : player.getItemBySlot(slot);
			if (stack.isEmpty()) continue;
			g.renderItem(stack, 0, row * 18);
			if (stack.isDamageableItem()) {
				int max = stack.getMaxDamage(), left = max - stack.getDamageValue();
				int color = left * 4 < max ? 0xFFFF6060 : 0xFFFFFFFF;
				switch (m.setting("style").choice()) {
					case "bar" -> {
						g.fill(20, row * 18 + 7, 52, row * 18 + 10, BACK);
						g.fill(20, row * 18 + 7, 20 + 32 * left / max, row * 18 + 10, color);
						width = Math.max(width, 52);
					}
					case "percent" -> {
						String s = 100 * left / max + "%";
						g.drawString(font, s, 20, row * 18 + 4, color, true);
						width = Math.max(width, 20 + font.width(s));
					}
					default -> {
						g.drawString(font, String.valueOf(left), 20, row * 18 + 4, color, true);
						width = Math.max(width, 20 + font.width(String.valueOf(left)));
					}
				}
			}
			row++;
		}
		if (row == 0) return preview ? text(g, 0x80FFFFFF, true, "Armor") : null;
		return new int[] {width, row * 18};
	}

	static void crosshair(GuiGraphics g) {
		Module m = AetherClient.module("crosshair");
		int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
		if (m.setting("outline").on()) {
			shape(g, m, cx, cy, 1, 0xFF000000);
		}
		shape(g, m, cx, cy, 0, m.setting("color").argb());
	}

	/** Draws the crosshair; grow=1 gives the outline behind it. */
	public static void shape(GuiGraphics g, Module m, int cx, int cy, int grow, int color) {
		int size = (int) Math.round(m.setting("size").number()), gap = (int) Math.round(m.setting("gap").number());
		switch (m.setting("shape").choice()) {
			case "cross" -> {
				rect(g, cx - gap - size, cy, size, 1, grow, color);
				rect(g, cx + gap + 1, cy, size, 1, grow, color);
				rect(g, cx, cy - gap - size, 1, size, grow, color);
				rect(g, cx, cy + gap + 1, 1, size, grow, color);
			}
			case "dot" -> rect(g, cx - size / 4, cy - size / 4, Math.max(1, size / 2), Math.max(1, size / 2), grow, color);
			case "square" -> {
				int r = size + gap;
				rect(g, cx - r, cy - r, r * 2 + 1, 1, grow, color);
				rect(g, cx - r, cy + r, r * 2 + 1, 1, grow, color);
				rect(g, cx - r, cy - r + 1, 1, r * 2 - 1, grow, color);
				rect(g, cx + r, cy - r + 1, 1, r * 2 - 1, grow, color);
			}
			default -> {
				int r = size + gap, steps = r * 8;
				for (int i = 0; i < steps; i++) {
					double a = i * Math.PI * 2 / steps;
					rect(g, cx + (int) Math.round(Math.cos(a) * r), cy + (int) Math.round(Math.sin(a) * r), 1, 1, grow, color);
				}
			}
		}
	}

	private static void rect(GuiGraphics g, int x, int y, int w, int h, int grow, int color) {
		g.fill(x - grow, y - grow, x + w + grow, y + h + grow, color);
	}
}
