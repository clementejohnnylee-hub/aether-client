package aether.client;

import net.minecraft.client.model.player.PlayerModel;

/** Short animations, seen on your own screen in third person. */
public final class Emotes {
	public static final String[] NAMES = {"wave", "dab", "clap", "salute", "shrug", "headbang"};
	private static int playing = -1;
	private static long started;

	public static boolean play(String name) {
		for (int i = 0; i < NAMES.length; i++) {
			if (!NAMES[i].equals(name)) continue;
			playing = i;
			started = System.currentTimeMillis();
			return true;
		}
		playing = -1;
		return name.equals("stop");
	}

	/** The emote being played, or null. */
	public static String current() {
		if (playing >= 0 && System.currentTimeMillis() - started > 6000) playing = -1;
		return playing < 0 ? null : NAMES[playing];
	}

	public static void apply(PlayerModel model) {
		String name = current();
		if (name == null) return;
		float t = (System.currentTimeMillis() - started) / 1000f;
		float ease = Math.min(1, t * 5);
		float beat = (float) Math.sin(t * 9);
		switch (name) {
			case "wave" -> {
				model.rightArm.xRot = 0;
				model.rightArm.zRot = ease * (2.6f + beat * 0.35f);
			}
			case "dab" -> {
				model.rightArm.xRot = -1.7f * ease;
				model.rightArm.yRot = -0.9f * ease;
				model.leftArm.xRot = -0.3f * ease;
				model.leftArm.zRot = -1.9f * ease;
				model.head.xRot = 0.5f * ease;
				model.head.yRot = -0.5f * ease;
			}
			case "clap" -> {
				float gap = Math.abs((float) Math.sin(t * 8)) * 0.45f;
				model.rightArm.xRot = model.leftArm.xRot = -1.4f * ease;
				model.rightArm.yRot = -0.55f * ease + gap;
				model.leftArm.yRot = 0.55f * ease - gap;
			}
			case "salute" -> {
				model.rightArm.xRot = -2.3f * ease;
				model.rightArm.yRot = -0.7f * ease;
				model.leftArm.xRot = 0;
			}
			case "shrug" -> {
				model.rightArm.xRot = model.leftArm.xRot = -0.5f * ease;
				model.rightArm.zRot = 0.9f * ease;
				model.leftArm.zRot = -0.9f * ease;
				model.head.zRot = 0.25f * ease;
			}
			default -> {
				model.head.xRot = 0.25f + beat * 0.45f;
				model.rightArm.xRot = -0.4f - beat * 0.5f;
				model.leftArm.xRot = -0.4f - beat * 0.5f;
			}
		}
	}

	private Emotes() {
	}
}
