package aether.client;

import aether.core.HudBox;
import aether.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Draws the on-screen mods. Each one is measured as it is drawn, for the editor. */
public final class Hud {
	private static final Map<String, int[]> SIZES = new HashMap<>();
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int BACK = 0x6F000000;
	public static final int MARGIN = 4;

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
		int x = MARGIN + box.x(g.guiWidth() - MARGIN * 2, size[0]), y = MARGIN + box.y(g.guiHeight() - MARGIN * 2, size[1]);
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
			case "compass" -> {
				return compass(g, m);
			}
			case "potions" -> {
				return potions(g, m, preview);
			}
			case "clock" -> {
				String t = m.setting("source").choice().equals("real") || mc.level == null
						? java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT))
						: gameClock(mc.level.getDayTime());
				return line(g, m, t);
			}
			case "days" -> {
				return line(g, m, "Day " + (mc.level == null ? 0 : mc.level.getDayTime() / 24000));
			}
			case "speed" -> {
				double v = player == null ? 0 : Math.hypot(player.getX() - player.xOld, player.getZ() - player.zOld) * 20;
				return line(g, m, String.format(Locale.ROOT, "%.1f blocks/s", v));
			}
			case "memory" -> {
				Runtime r = Runtime.getRuntime();
				return line(g, m, "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB");
			}
			case "server" -> {
				return line(g, m, mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Singleplayer");
			}
			case "biome" -> {
				String biome = player == null ? "plains" : mc.level.getBiome(player.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("unknown");
				return line(g, m, "Biome: " + biome.replace('_', ' '));
			}
			case "light" -> {
				return line(g, m, "Light " + (player == null ? 15 : mc.level.getBrightness(LightLayer.BLOCK, player.blockPosition())));
			}
			case "saturation" -> {
				return line(g, m, String.format(Locale.ROOT, "Saturation %.1f", player == null ? 5f : player.getFoodData().getSaturationLevel()));
			}
			case "itemcount" -> {
				ItemStack held = player == null ? ItemStack.EMPTY : player.getMainHandItem();
				if (held.isEmpty()) return preview ? line(g, m, "Item count") : null;
				int count = 0;
				for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
					ItemStack stack = player.getInventory().getItem(i);
					if (ItemStack.isSameItem(stack, held)) count += stack.getCount();
				}
				return line(g, m, held.getHoverName().getString() + " x" + count);
			}
			case "combo" -> {
				return line(g, m, Tweaks.combo == 0 ? "No combo" : Tweaks.combo + " combo");
			}
			case "reach" -> {
				return line(g, m, Tweaks.reach == 0 ? "No hits yet" : String.format(Locale.ROOT, "%.2f blocks", Tweaks.reach));
			}
			case "stopwatch" -> {
				return line(g, m, Tweaks.stopwatch());
			}
			case "playtime" -> {
				return line(g, m, "Played " + Tweaks.playtime());
			}
			case "pack" -> {
				String pack = "Default";
				for (var p : mc.getResourcePackRepository().getSelectedPacks()) {
					if (p.getId().startsWith("file/")) pack = p.getTitle().getString();
				}
				return line(g, m, "Pack: " + pack);
			}
			case "waypoints" -> {
				return waypoints(g, m, preview);
			}
			case "cooldowns" -> {
				List<String> lines = new ArrayList<>();
				if (player != null) {
					for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
						ItemStack stack = player.getInventory().getItem(i);
						float left = stack.isEmpty() ? 0 : player.getCooldowns().getCooldownPercent(stack, 0);
						String s = stack.getHoverName().getString() + " " + Math.round(left * 100) + "%";
						if (left > 0 && !lines.contains(s)) lines.add(s);
					}
				}
				return list(g, m, lines, preview ? "Cooldowns" : null);
			}
			case "tracker" -> {
				List<String> lines = new ArrayList<>();
				if (player != null) {
					for (var item : List.of(Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.ARROW)) {
						int count = 0;
						for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
							ItemStack stack = player.getInventory().getItem(i);
							if (stack.is(item)) count += stack.getCount();
						}
						if (count > 0) lines.add(new ItemStack(item).getHoverName().getString() + ": " + count);
					}
				}
				return list(g, m, lines, preview ? "Item tracker" : null);
			}
			case "pvpinfo" -> {
				if (mc.crosshairPickEntity instanceof LivingEntity target) {
					return list(g, m, List.of(target.getName().getString(),
							String.format(Locale.ROOT, "%.1f / %.0f HP", target.getHealth(), target.getMaxHealth())), null);
				}
				return preview ? line(g, m, "PvP info") : null;
			}
			case "waila" -> {
				if (mc.hitResult instanceof EntityHitResult e) return line(g, m, e.getEntity().getName().getString());
				if (mc.level != null && mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
					return line(g, m, mc.level.getBlockState(b.getBlockPos()).getBlock().getName().getString());
				}
				return preview ? line(g, m, "Looking at") : null;
			}
			case "teamview" -> {
				List<String> lines = new ArrayList<>();
				if (player != null) {
					for (var other : mc.level.players()) {
						if (other != player && player.isAlliedTo(other)) lines.add(other.getName().getString() + " " + Math.round(other.distanceTo(player)) + "m");
					}
				}
				return list(g, m, lines, preview ? "Team view" : null);
			}
			default -> {
				return null;
			}
		}
	}

	private static int[] line(GuiGraphics g, Module m, String value) {
		return text(g, m.setting("color").argb(), true, value);
	}

	private static int[] list(GuiGraphics g, Module m, List<String> lines, String empty) {
		if (lines.isEmpty()) return empty == null ? null : line(g, m, empty);
		return text(g, m.setting("color").argb(), true, lines.toArray(String[]::new));
	}

	private static String gameClock(long dayTime) {
		long minutes = (dayTime % 24000 + 6000) % 24000 * 60 / 1000;
		return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
	}

	/** Each saved place with an arrow toward it. */
	private static int[] waypoints(GuiGraphics g, Module m, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		var points = mc.player == null ? List.<aether.core.Waypoints.Point>of()
				: AetherClient.waypoints.in(Tweaks.world(mc), Tweaks.dimension(mc));
		if (points.isEmpty()) return preview ? line(g, m, "Waypoints") : null;
		String[] arrows = {"ahead", "right", "behind", "left"};
		List<String> lines = new ArrayList<>();
		for (var p : points.subList(0, Math.min(6, points.size()))) {
			double dx = p.x() + 0.5 - mc.player.getX(), dz = p.z() + 0.5 - mc.player.getZ();
			float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot());
			String way = arrows[Math.floorMod(Math.round(turn / 90), 4)];
			String distance = m.setting("distance").on() ? " " + Math.round(Math.hypot(dx, dz)) + "m" : "";
			lines.add(p.name() + distance + " " + way);
		}
		return text(g, m.setting("color").argb(), true, lines.toArray(String[]::new));
	}

	private static int[] text(GuiGraphics g, int color, boolean background, String... lines) {
		int w = 46;
		for (String line : lines) w = Math.max(w, Ui.width(line) + 12);
		int h = lines.length * 10 + 5;
		if (background) g.fill(0, 0, w, h, BACK);
		for (int i = 0; i < lines.length; i++) {
			Ui.text(g, lines[i], lines.length == 1 ? (w - Ui.width(lines[0])) / 2 : 6, 3 + i * 10, color, !background);
		}
		return new int[] {w, h};
	}

	private static void key(GuiGraphics g, Module m, String id, String label, boolean down, int x, int y, int w, int h) {
		float press = Ui.toward("key-" + id, down ? 1 : 0);
		int pressed = m.setting("pressed").argb();
		g.fill(x, y, x + w, y + h, Ui.mix(BACK, pressed, press));
		// Text turns dark on a light key so it stays readable.
		boolean bright = (pressed >> 16 & 255) * 3 + (pressed >> 8 & 255) * 6 + (pressed & 255) > 1300;
		int color = bright ? Ui.mix(Ui.WHITE, 0xFF101014, press) : Ui.WHITE;
		if (label.isEmpty()) g.fill(x + 20, y + h / 2 - 1, x + w - 20, y + h / 2 + 1, color);
		else Ui.text(g, label, x + (w - Ui.width(label)) / 2, y + (h - 8) / 2, color, false);
	}

	private static int[] keystrokes(GuiGraphics g, Module m) {
		var o = Minecraft.getInstance().options;
		key(g, m, "w", "W", o.keyUp.isDown(), 24, 0, 22, 22);
		key(g, m, "a", "A", o.keyLeft.isDown(), 0, 24, 22, 22);
		key(g, m, "s", "S", o.keyDown.isDown(), 24, 24, 22, 22);
		key(g, m, "d", "D", o.keyRight.isDown(), 48, 24, 22, 22);
		int y = 48;
		if (m.setting("mouse").on()) {
			key(g, m, "lmb", "LMB", o.keyAttack.isDown(), 0, y, 34, 20);
			key(g, m, "rmb", "RMB", o.keyUse.isDown(), 36, y, 34, 20);
			y += 22;
		}
		if (m.setting("space").on()) {
			key(g, m, "space", "", o.keyJump.isDown(), 0, y, 70, 14);
			y += 16;
		}
		return new int[] {70, y - 2};
	}

	/** A sliding strip of compass directions with the one you face in the middle. */
	private static int[] compass(GuiGraphics g, Module m) {
		var player = Minecraft.getInstance().player;
		float yaw = player == null ? 0 : player.getYRot();
		String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		int w = 150;
		g.fill(0, 0, w, 24, BACK);
		for (int i = 0; i < 24; i++) {
			float delta = Mth.wrapDegrees(i * 15 - yaw);
			if (Math.abs(delta) > 68) continue;
			float x = w / 2f + delta, fade = 1 - Math.abs(delta) / 90;
			Ui.round(g, x - 0.5f, 18, 1, i % 3 == 0 ? 4 : 2, 0, Ui.alpha(0xFFFFFF, (int) (200 * fade)));
			if (i % 3 == 0) Ui.center(g, names[i / 3], Math.round(x), 6, Ui.alpha(0xFFFFFF, (int) (255 * fade)));
		}
		Ui.round(g, w / 2f - 0.75f, 1, 1.5f, 4, 0.75f, m.setting("color").argb());
		return new int[] {w, 24};
	}

	private static int[] potions(GuiGraphics g, Module m, boolean preview) {
		var mc = Minecraft.getInstance();
		List<MobEffectInstance> effects = mc.player == null ? List.of() : new ArrayList<>(mc.player.getActiveEffects());
		if (effects.isEmpty()) return preview ? text(g, 0xFFFFFFFF, true, "Potion effects") : null;
		boolean time = m.setting("time").on();
		List<String> names = new ArrayList<>(), times = new ArrayList<>();
		int w = 70;
		for (MobEffectInstance effect : effects) {
			String name = effect.getEffect().value().getDisplayName().getString();
			if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
			names.add(name);
			times.add(MobEffectUtil.formatDuration(effect, 1, mc.level.tickRateManager().tickrate()).getString());
			w = Math.max(w, Ui.width(name) + 32);
		}
		int h = effects.size() * 24 + 3;
		g.fill(0, 0, w, h, BACK);
		for (int i = 0; i < effects.size(); i++) {
			int y = 3 + i * 24;
			g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effects.get(i).getEffect()), 5, y + 2, 18, 18);
			Ui.text(g, names.get(i), 27, y + (time ? 2 : 7), Ui.WHITE, false);
			if (time) Ui.text(g, times.get(i), 27, y + 12, Ui.MUTED, false);
		}
		return new int[] {w, h};
	}

	private static int[] armor(GuiGraphics g, Module m, boolean preview) {
		var player = Minecraft.getInstance().player;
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
						Ui.round(g, 20, row * 18 + 7, 32, 3, 1.5f, BACK);
						Ui.round(g, 20, row * 18 + 7, 32f * left / max, 3, 1.5f, color);
						width = Math.max(width, 52);
					}
					case "percent" -> {
						String s = 100 * left / max + "%";
						Ui.text(g, s, 20, row * 18 + 4, color, true);
						width = Math.max(width, 20 + Ui.width(s));
					}
					default -> {
						Ui.text(g, String.valueOf(left), 20, row * 18 + 4, color, true);
						width = Math.max(width, 20 + Ui.width(String.valueOf(left)));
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
		if (m.setting("outline").on()) shape(g, m, cx, cy, 0.5f, 0xFF000000);
		shape(g, m, cx, cy, 0, m.setting("color").argb());
	}

	/** Draws the crosshair with rounded ends; grow above zero gives the outline behind it. */
	public static void shape(GuiGraphics g, Module m, int cx, int cy, float grow, int color) {
		float size = (float) m.setting("size").number(), gap = (float) m.setting("gap").number();
		switch (m.setting("shape").choice()) {
			case "cross" -> {
				bar(g, cx - gap - size, cy - 0.5f, size, 1, grow, color);
				bar(g, cx + gap, cy - 0.5f, size, 1, grow, color);
				bar(g, cx - 0.5f, cy - gap - size, 1, size, grow, color);
				bar(g, cx - 0.5f, cy + gap, 1, size, grow, color);
			}
			case "dot" -> Ui.dot(g, cx, cy, Math.max(1, size / 3) + grow, color);
			case "square" -> {
				float r = size + gap;
				bar(g, cx - r, cy - r, r * 2, 1, grow, color);
				bar(g, cx - r, cy + r - 1, r * 2, 1, grow, color);
				bar(g, cx - r, cy - r, 1, r * 2, grow, color);
				bar(g, cx + r - 1, cy - r, 1, r * 2, grow, color);
			}
			default -> {
				float r = size + gap;
				int steps = (int) (r * 10);
				for (int i = 0; i < steps; i++) {
					double a = i * Math.PI * 2 / steps;
					Ui.dot(g, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, 0.6f + grow, color);
				}
			}
		}
	}

	private static void bar(GuiGraphics g, float x, float y, float w, float h, float grow, int color) {
		Ui.round(g, x - grow, y - grow, w + grow * 2, h + grow * 2, 0.5f, color);
	}
}
