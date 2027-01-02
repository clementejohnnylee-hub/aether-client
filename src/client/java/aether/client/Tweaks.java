package aether.client;

import aether.client.mixin.OptionMixin;
import aether.core.Module;
import aether.core.Waypoints;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.EntityHitResult;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** The mods that change how the game behaves, plus what some HUD mods need to remember. */
public final class Tweaks {
	private static final Map<String, Object> BORROWED = new HashMap<>();
	private static final Map<String, Boolean> DEBUG = new HashMap<>();
	private static final long STARTED = System.currentTimeMillis();
	private static long watchStart, watchTotal, lastHit;
	private static boolean watching, looking, snapping;
	private static CameraType before;
	public static int combo;
	public static float tooltipScroll;
	public static double reach;
	public static float lookYaw, lookPitch;

	public static void init() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			Minecraft mc = Minecraft.getInstance();
			if (level.isClientSide() && player == mc.player) {
				long now = System.currentTimeMillis();
				combo = now - lastHit > 3000 ? 1 : combo + 1;
				lastHit = now;
				if (AetherClient.module("crits").enabled) {
					for (int i = 0; i < (int) Math.round(AetherClient.module("crits").setting("amount").number()); i++) {
						mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
						if (AetherClient.module("crits").setting("sharp").on()) mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
					}
				}
				if (mc.hitResult instanceof EntityHitResult e) reach = player.getEyePosition().distanceTo(e.getLocation());
			}
			return InteractionResult.PASS;
		});
	}

	private static boolean on(String id) {
		return AetherClient.module(id).enabled;
	}

	/** Holds a vanilla option at a value and puts the old one back afterwards. */
	@SuppressWarnings("unchecked")
	private static <T> void borrow(String id, OptionInstance<T> option, T value, boolean wanted) {
		if (wanted) {
			BORROWED.putIfAbsent(id, option.get());
			if (!option.get().equals(value)) ((OptionMixin) (Object) option).aether$setValue(value);
		} else if (BORROWED.containsKey(id)) {
			((OptionMixin) (Object) option).aether$setValue(BORROWED.remove(id));
		}
	}

	private static void debug(Minecraft mc, Identifier entry, String id) {
		boolean wanted = on(id);
		if (DEBUG.getOrDefault(id, false) == wanted) return;
		DEBUG.put(id, wanted);
		mc.debugEntries.setStatus(entry, wanted ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
	}

	/** Puts every borrowed option back, used when the game closes. */
	public static void restore(Minecraft mc) {
		borrow("fullbright", mc.options.gamma(), 16.0, false);
		borrow("hurtcam", mc.options.damageTiltStrength(), 0.0, false);
		borrow("fov", mc.options.fovEffectScale(), 0.0, false);
		borrow("bobbing", mc.options.bobView(), false, false);
		borrow("sneak", mc.options.toggleCrouch(), true, false);
		borrow("menublur", mc.options.menuBackgroundBlurriness(), 0, false);
	}

	public static void tick(Minecraft mc) {
		Death.tick(mc);
		Badge.tick(mc);
		borrow("fullbright", mc.options.gamma(), 16.0, on("fullbright"));
		borrow("hurtcam", mc.options.damageTiltStrength(), 0.0, on("hurtcam"));
		borrow("fov", mc.options.fovEffectScale(), 0.0, on("fov"));
		borrow("bobbing", mc.options.bobView(), false, on("bobbing"));
		borrow("sneak", mc.options.toggleCrouch(), true, on("sneak"));
		borrow("menublur", mc.options.menuBackgroundBlurriness(), (int) Math.round(AetherClient.module("menublur").setting("amount").number()), on("menublur"));
		if (mc.screen == null) tooltipScroll = 0;
		debug(mc, DebugScreenEntries.ENTITY_HITBOXES, "hitbox");
		debug(mc, DebugScreenEntries.CHUNK_BORDERS, "chunks");

		Visuals.tick(mc);
		while (AetherClient.textKey.consumeClick()) {
			if (on("autotext") && mc.player != null) mc.player.connection.sendChat(AetherClient.module("autotext").setting("message").choice());
		}
		while (AetherClient.watchKey.consumeClick()) toggleStopwatch();
		while (AetherClient.waypointKey.consumeClick()) addWaypoint(mc);
		views(mc);
		if (mc.player != null && mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;

		ClientLevel level = mc.level;
		if (level == null) return;
		if (on("time")) {
			long time = switch (AetherClient.module("time").setting("time").choice()) {
				case "sunrise" -> 23000;
				case "sunset" -> 12800;
				case "midnight" -> 18000;
				default -> 6000;
			};
			level.setTimeFromServer(level.getGameTime(), time, false);
		}
		if (on("weather")) {
			String weather = AetherClient.module("weather").setting("weather").choice();
			level.setRainLevel(weather.equals("clear") ? 0 : 1);
			level.setThunderLevel(weather.equals("thunder") ? 1 : 0);
		}
	}

	/** Freelook and snaplook are both held keys that borrow the camera. */
	private static void views(Minecraft mc) {
		boolean play = mc.player != null && mc.screen == null;
		boolean look = play && on("freelook") && AetherClient.lookKey.isDown();
		boolean snap = !look && play && on("snaplook") && AetherClient.snapKey.isDown();
		if ((look || snap) && !looking && !snapping) before = mc.options.getCameraType();
		if (look && !looking) {
			lookYaw = mc.player.getYRot();
			lookPitch = mc.player.getXRot();
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		if (snap && !snapping) {
			boolean front = AetherClient.module("snaplook").setting("view").choice().equals("front");
			mc.options.setCameraType(front ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK);
		}
		if (!look && !snap && (looking || snapping)) mc.options.setCameraType(before);
		looking = look;
		snapping = snap;
	}

	public static boolean isLooking() {
		return looking;
	}

	/** Moves the freelook camera instead of the player. */
	public static void look(double yaw, double pitch) {
		lookYaw += (float) (yaw * 0.15);
		lookPitch = (float) Math.clamp(lookPitch + pitch * 0.15, -90, 90);
	}

	public static void toggleStopwatch() {
		long now = System.currentTimeMillis();
		if (!AetherClient.module("stopwatch").enabled) return;
		// Start, stop, then clear.
		if (watching) {
			watchTotal += now - watchStart;
			watching = false;
		} else if (watchTotal > 0) {
			watchTotal = 0;
		} else {
			watchStart = now;
			watching = true;
		}
	}

	public static boolean watchRunning() {
		return watching;
	}

	public static String stopwatch() {
		long ms = watchTotal + (watching ? System.currentTimeMillis() - watchStart : 0);
		return String.format(java.util.Locale.ROOT, "%02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10);
	}

	public static String playtime() {
		long s = (System.currentTimeMillis() - STARTED) / 1000;
		return String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
	}

	public static String world(Minecraft mc) {
		if (mc.getSingleplayerServer() != null) return mc.getSingleplayerServer().getWorldData().getLevelName();
		return mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "unknown";
	}

	public static String dimension(Minecraft mc) {
		return mc.level.dimension().identifier().toString();
	}

	public static void addWaypoint(Minecraft mc) {
		if (mc.player == null || !on("waypoints")) return;
		try {
			AetherClient.waypoints.add(world(mc), dimension(mc), mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
		} catch (IOException e) {
			org.slf4j.LoggerFactory.getLogger("aether").error("Could not save the waypoint", e);
		}
	}

	public static Component stamp(Component message) {
		if (!on("chattime")) return message;
		String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
		return Component.literal("[" + time + "] ").append(message);
	}

	private Tweaks() {
	}
}
