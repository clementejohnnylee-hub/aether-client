package aether.client.cosmetics;

import net.minecraft.resources.Identifier;
import aether.client.Ui;

/** Cape textures painted in code. Animated capes are a short loop of frames made as they are needed. */
public final class CapeArt {
	/** Texture pixels per cape pixel for still and animated capes. */
	private static final int STILL = 8, MOVING = 4, FRAMES = 16;

	public static Identifier texture(Cosmetic cape, int color, double time) {
		if (cape.id.startsWith("sat_")) return SaturnCapes.texture(cape, color, time);
		boolean moving = cape.animated;
		int frame = moving ? (int) Math.floorMod((long) (time * 10), (long) FRAMES) : 0;
		int detail = moving ? MOVING : STILL;
		double phase = frame / (double) FRAMES;
		return Ui.image("cape-" + cape.id + "-" + color + "-" + frame, 64 * detail, 32 * detail, moving ? 1 : 2,
				(x, y) -> pixel(cape.id, color, x / detail, y / detail, phase));
	}

	/** Colour at a point of a 64 by 32 cape; the visible back is x 1 to 11, y 1 to 17. */
	static int pixel(String id, int c, double x, double y, double phase) {
		if (id.startsWith("sat_")) return SaturnCapes.pixel(id, c, x, y, phase);
		double lx = x >= 12 && x < 22 ? x - 12 : x - 1;
		double ly = y - 1;
		double dx = lx - 5, dy = ly - 7;
		double d = Math.hypot(dx, dy);
		double turn = phase * Math.PI * 2;
		switch (id) {
			case "cape_sakura" -> {
				double[][] blooms = {{3, 4}, {7.5, 8}, {2.5, 12}};
				for (double[] b : blooms) {
					double bx = lx - b[0], by = ly - b[1], r = Math.hypot(bx, by);
					if (r < 0.5) return 0xFFFFE27A;
					if (r < 1.6 + 0.45 * Math.cos(Math.atan2(by, bx) * 5)) return c;
				}
				if (speck(x, y, 19)) return Ui.mix(c, 0xFFFFFFFF, 0.5f);
				return Ui.mix(0xFF1D1330, 0xFF5A2A55, (float) (ly / 16));
			}
			case "cape_synth" -> {
				if (ly < 8) {
					if (Math.hypot(dx, ly - 7) < 3.4 && (ly < 5 || Math.floorMod((int) (ly * 2), 2) == 0)) return Ui.mix(0xFFFFE27A, c, (float) (ly / 8));
					return Ui.mix(0xFF120A2E, 0xFF4A1A5E, (float) (ly / 8));
				}
				double depth = ly - 8;
				boolean across = (Math.sqrt(depth) * 3 - phase * 2 + 20) % 1 < 0.2;
				boolean along = Math.abs((dx / (1 + depth * 0.35) + 20) % 1 - 0.5) > 0.4;
				return across || along ? c : 0xFF0D0820;
			}
			case "cape_ocean" -> {
				int out = Ui.mix(0xFF9FD6F5, 0xFF3A8FD0, (float) (ly / 7));
				for (int i = 0; i < 4; i++) {
					double wave = 5 + i * 3 + Math.sin(lx * 0.9 + turn + i * 1.8) * 0.8;
					if (ly > wave) out = ly < wave + 0.5 ? 0xFFFFFFFF : Mesh.shade(c, 1.1 - i * 0.2);
				}
				return out;
			}
			case "cape_storm" -> {
				int jump = (int) Math.floor(phase * 8);
				double bolt = 5 + Math.sin(ly * 1.9 + jump * 2.3) * 1.3 + Math.sin(ly * 4.1) * 0.5;
				boolean strike = jump % 4 < 3;
				if (strike && Math.abs(lx - bolt) < 0.55) return 0xFFFFFFFF;
				float glow = strike ? (float) Math.max(0, 1 - Math.abs(lx - bolt) / 3) : 0;
				return Ui.mix(Ui.mix(0xFF0A0E1C, 0xFF232B45, (float) (ly / 16)), c, glow * 0.7f);
			}
			case "cape_checker" -> {
				return Math.floorMod((int) Math.floor(lx / 2) + (int) Math.floor(ly / 2), 2) == 0 ? c : 0xFF111116;
			}
			case "cape_fade" -> {
				return Ui.mix(0xFF120A10, c, (float) Math.max(0, Math.min(1, (ly - 4) / 11)));
			}
			case "cape_crescent" -> {
				if (d < 3.2 && Math.hypot(dx - 1.5, dy + 0.9) > 2.8) return c;
				return speck(x, y, 23) ? 0xFFFFFFFF : Ui.mix(0xFF0A1030, 0xFF1B2A66, (float) (ly / 16));
			}
			case "cape_royal" -> {
				double edge = Math.min(Math.min(lx, 10 - lx), Math.min(ly, 16 - ly));
				return edge < 1.2 ? 0xFFF2C14E : c;
			}
			case "cape_galaxy" -> {
				double swirl = Math.sin(Math.atan2(dy, dx) * 2 + d * 0.9 - turn);
				int sky = Ui.mix(0xFF0B0720, c, (float) Math.max(0, swirl * (1 - d / 10)));
				return speck(x, y, 13) ? 0xFFFFFFFF : sky;
			}
			case "cape_flame" -> {
				double top = 9 - Math.sin(lx * 1.3 + turn) * 2 - Math.sin(lx * 2.9 - turn * 2) * 1.3;
				if (ly < top) return Ui.mix(0xFF140608, 0xFF3A0C0C, (float) (ly / 16));
				return Ui.mix(c, 0xFFFFE27A, (float) Math.min(1, (ly - top) / 8));
			}
			case "cape_matrix" -> {
				int column = (int) Math.floor(lx);
				double fall = (ly / 16 - phase + column * 0.37 + 2) % 1;
				boolean dot = y % 1 < 0.7 && x % 1 < 0.7;
				return dot ? Ui.mix(0xFF04120A, c, (float) Math.pow(fall, 3)) : 0xFF04120A;
			}
			case "cape_pulse" -> {
				return (d / 4 - phase + 4) % 1 < 0.22 ? c : 0xFF0C1226;
			}
			case "cape_aurora" -> {
				double band = 6 + Math.sin(lx * 0.6 + turn) * 2.2;
				float glow = (float) Math.max(0, 1 - Math.abs(ly - band) / 4.5);
				int out = Ui.mix(0xFF07102A, c, glow);
				return speck(x, y, 29) ? 0xFFFFFFFF : out;
			}
			case "cape_stripes" -> {
				return Math.abs(lx - 3.6) < 0.8 || Math.abs(lx - 6.4) < 0.8 ? 0xFFF4F1EA : c;
			}
			case "cape_camo" -> {
				double n = Math.sin(lx * 1.1 + Math.sin(ly * 0.7) * 2) + Math.sin(ly * 0.9 + Math.sin(lx * 0.8) * 2);
				return Mesh.shade(c, n > 0.6 ? 1.35 : n < -0.6 ? 0.55 : 1);
			}
			case "cape_heart" -> {
				double hx = dx / 3.6, hy = -dy / 3.6 + 0.2, q = hx * hx + hy * hy - 1;
				return q * q * q - hx * hx * hy * hy * hy <= 0 ? c : 0xFF1C0E18;
			}
			case "cape_star" -> {
				double reach = 2.4 + 1.8 * Math.pow(Math.abs(Math.cos((Math.atan2(dy, dx) + Math.PI / 2) * 2.5)), 4);
				return d < reach ? c : 0xFF101A38;
			}
			case "cape_mountain" -> {
				double peak = Math.min(6 + Math.abs(lx - 3) * 1.4, 9 + Math.abs(lx - 8) * 1.2);
				if (ly > peak) return ly < peak + 1.2 ? 0xFFF4F1EA : 0xFF2A2140;
				if (Math.hypot(lx - 7.5, ly - 4) < 1.6) return 0xFFFFE27A;
				return Ui.mix(0xFF3A2466, c, (float) (ly / 10));
			}
			default -> {
				// The solid cloaks, with a faint shade towards the hem.
				return Mesh.shade(c, 1.08 - 0.16 * ly / 16);
			}
		}
	}
	private static boolean speck(double x, double y, int rarity) {
		return Math.floorMod((int) x * 31 + (int) y * 17, rarity) == 0 && Math.hypot(x % 1 - 0.5, y % 1 - 0.5) < 0.24;
	}
}
