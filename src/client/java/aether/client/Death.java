package aether.client;

import aether.core.Module;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Other ways to fall over, and a moment to watch your own death. Only on your screen. */
public final class Death {
	private static final long WATCH_MILLIS = 2000;
	private static long died;
	private static CameraType before;

	private static Module module() {
		return AetherClient.module("deathanim");
	}

	/** Moves the body for the chosen style. */
	public static void pose(PoseStack pose, float deathTime) {
		float t = Math.min(1, deathTime / 20f);
		switch (module().setting("style").choice()) {
			case "rise" -> {
				pose.translate(0, t * t * 2.2f, 0);
				pose.mulPose(Axis.YP.rotationDegrees(t * 360));
				float size = 1 - t * 0.6f;
				pose.scale(size, size, size);
			}
			case "spin" -> {
				pose.mulPose(Axis.YP.rotationDegrees(t * t * 1080));
				float size = 1 - t * 0.95f;
				pose.scale(size, size, size);
			}
			case "sink" -> {
				pose.translate(0, -t * 2.2f, 0);
				pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(deathTime * 1.4f) * 6));
			}
			default -> {
				pose.translate(0, (float) Math.sin(t * Math.PI) * 1.2f + 0.6f * t, 0);
				pose.mulPose(Axis.XP.rotationDegrees(-450 * t));
				pose.translate(0, -0.6f * t, 0);
			}
		}
	}

	private static boolean wanted(Minecraft mc) {
		return module().enabled && module().setting("own").on() && mc.player != null && mc.player.isDeadOrDying();
	}

	/** True while the death screen should stay out of the way. */
	public static boolean watching() {
		return wanted(Minecraft.getInstance()) && (died == 0 || System.currentTimeMillis() - died < WATCH_MILLIS);
	}

	static void tick(Minecraft mc) {
		if (wanted(mc)) {
			if (died == 0) {
				died = System.currentTimeMillis();
				before = mc.options.getCameraType();
				mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			}
		} else if (died != 0) {
			died = 0;
			if (before != null) mc.options.setCameraType(before);
			before = null;
		}
		if (mc.level == null || !module().enabled || !module().setting("particles").on()) return;
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living) || living.deathTime != 1) continue;
			for (int i = 0; i < 16; i++) {
				mc.level.addParticle(i % 2 == 0 ? ParticleTypes.SOUL : ParticleTypes.END_ROD,
						living.getRandomX(0.8), living.getRandomY(), living.getRandomZ(0.8), 0, 0.05 + i * 0.004, 0);
			}
		}
	}
}
