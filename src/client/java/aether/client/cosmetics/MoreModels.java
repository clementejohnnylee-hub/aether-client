package aether.client.cosmetics;

import static aether.client.cosmetics.Mesh.shade;
import static aether.client.cosmetics.Mesh.v;

/** The second set of Aether models, in the same units as Models. */
final class MoreModels {
	private static final int WHITE = 0xFFF4F1EA, GOLD = 0xFFF2C14E, DARK = 0xFF23212E;

	// ---- wings ----

	static void angel(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			Models.shoulder(m, side, t, 1.8, 0.28);
			for (int i = 0; i < 10; i++) {
				double f = i / 9.0, x = 1.5 + f * 14, y = 2 + Math.sin(f * 2.6) * 6;
				Models.feather(m, x, y, 0.3 + i * 0.02, -1.55 + f * 1.3, 6 + f * 8, 2.8, shade(c, 0.92));
				Models.feather(m, x, y, 0.05 - i * 0.02, -1.45 + f * 1.1, 3 + f * 4, 2.2, c);
			}
			m.limb(v(0, 0, 0), v(8, 7, 0), 2, 1.4, c).limb(v(8, 7, 0), v(15.5, 4, 0), 1.4, 0.5, c);
			m.pop();
		}
	}

	static void bat(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			Models.shoulder(m, side, t, 3.0, 0.4);
			double[] elbow = v(7, 6, 0.4);
			double[][] tips = {v(17, 10, 0.8), v(15, 1, 0.6), v(9, -4, 0.4), v(2, -4, 0.2)};
			Models.membrane(m, elbow, tips, c);
			m.limb(v(0, 0, 0), elbow, 1.4, 1, shade(c, 0.6));
			for (double[] tip : tips) m.limb(elbow, tip, 0.6, 0.15, shade(c, 0.6));
			m.limb(elbow, v(7.6, 9, 0.4), 0.7, 0, WHITE);
			m.pop();
		}
	}

	static void butterfly(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(0.6, -4, 2.6).turnY(-0.45 - Math.sin(t * 4) * 0.45);
			m.fan(0, c, 0, 0, 1, 7, 7, 13, 14, 11, 14, 5, 8, 0);
			m.fan(0, shade(c, 0.8), 0, -1, 9, -1, 11, -6, 7, -10, 3, -7);
			m.fan(-0.1, DARK, 10, 8, 12, 10, 13, 8, 11, 6.5);
			m.fan(-0.1, WHITE, 6, 6, 7.5, 8, 9, 6, 7.5, 4.5);
			m.fan(-0.1, WHITE, 6, -4.5, 7, -3.5, 8, -4.5, 7, -6);
			m.pop();
		}
	}

	static void mecha(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			Models.shoulder(m, side, t, 1.0, 0.12);
			m.limb(v(0, 0, 0), v(7, 5, 0), 2.2, 2, 0xFF8C93A6);
			m.glow(true);
			for (int i = 0; i < 5; i++) {
				double y = 10 - i * 4.2;
				m.limb(v(7, 5 - i * 0.8, 0), v(18 - i * 1.6, y, 0), 2, 0.2, i % 2 == 0 ? c : shade(c, 0.7));
			}
			m.sphere(7, 5, -0.6, 1.3, WHITE).glow(false).pop();
		}
	}

	static void leaf(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			Models.shoulder(m, side, t, 1.4, 0.22);
			for (int i = 0; i < 6; i++) Models.feather(m, 1 + i * 1.2, 1 + i * 0.6, 0.1 * i, 1.0 - i * 0.42, 14 - i * 0.6, 4.6, shade(c, 1 + (i % 2) * 0.3));
			m.limb(v(0, 0, 0), v(8, 5, 0), 1.2, 0.5, 0xFF6B4A2B);
			m.pop();
		}
	}

	// ---- hats and halos ----

	static void crown(Mesh m, double t, int c) {
		m.box(-4.5, 7.6, -4.5, 9, 1.8, 0.6, c).box(-4.5, 7.6, 3.9, 9, 1.8, 0.6, c).box(-4.5, 7.6, -4.5, 0.6, 1.8, 9, c).box(3.9, 7.6, -4.5, 0.6, 1.8, 9, c);
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				if (x != 0 || z != 0) m.limb(v(x * 4.1, 9.2, z * 4.1), v(x * 4.1, 12, z * 4.1), 1.4, 0, shade(c, 1.15));
			}
		}
		m.gem(0, 8.5, -4.8, 0.8, 1.6, 0xFFE0445A);
	}

	static void topHat(Mesh m, double t, int c) {
		m.tube(8, 8.5, 6.4, 6.4, 18, c).ring(8.5, 0, 6.4, 18, shade(c, 1.2)).tube(8.5, 15, 3.8, 4.1, 18, c).ring(15, 0, 4.1, 18, shade(c, 1.25));
		m.tube(9, 10.4, 4, 4, 18, 0xFFC4202C);
	}

	static void wizard(Mesh m, double t, int c) {
		m.ring(8.2, 0, 7, 18, shade(c, 0.85)).tube(8.2, 13, 4.6, 2.6, 16, c);
		m.limb(v(0, 12.8, 0), v(0.6, 16.5, 1), 4, 2, c).limb(v(0.6, 16.5, 1), v(1, 18.5, 3.6), 2, 0, shade(c, 1.15));
		m.tube(8.3, 9.4, 4.75, 4.5, 16, GOLD);
		m.glow(true).push().move(0, 11.4, -3.9);
		Models.star(m, 1.3, GOLD);
		m.pop().glow(false);
	}

	static void santa(Mesh m, double t, int c) {
		m.tube(7.4, 9.2, 5.2, 5.2, 16, WHITE).ring(9.2, 0, 5.2, 16, WHITE).tube(9.2, 12.5, 4.4, 2.6, 16, c);
		m.limb(v(0, 12.3, 0), v(5, 13.5, 1), 4, 2, c).limb(v(5, 13.5, 1), v(7.6, 10, 1.4), 2, 0.8, c);
		m.sphere(7.8, 9.4, 1.4, 1.4, WHITE);
	}

	static void catEars(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			m.limb(v(2.6, 8, -1), v(3.8, 11.6, -1), 3.2, 0, c).limb(v(2.6, 8.4, -2), v(3.5, 10.4, -1.8), 1.6, 0, 0xFFFF8FAB);
			m.pop();
		}
	}

	static void bunnyEars(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(2.2, 8, 0).turnZ(-0.18 - Math.sin(t * 2 + side) * 0.05);
			m.box(-1.1, 0, -0.6, 2.2, 7.5, 1.2, c).sphere(0, 7.5, 0, 1.1, c).box(-0.5, 1, -0.75, 1, 5.8, 0.2, 0xFFFF9DBB);
			m.pop();
		}
	}

	static void headphones(Mesh m, double t, int c) {
		m.box(-4.8, 8, -0.8, 9.6, 0.9, 1.6, DARK).box(-5, 4, -0.6, 0.6, 4.6, 1.2, DARK).box(4.4, 4, -0.6, 0.6, 4.6, 1.2, DARK);
		m.box(-5.8, 2.4, -2, 1.6, 3.8, 4, c).box(4.2, 2.4, -2, 1.6, 3.8, 4, c);
		m.glow(true).box(-6, 3.6, -0.8, 0.3, 1.4, 1.6, WHITE).box(5.7, 3.6, -0.8, 0.3, 1.4, 1.6, WHITE).glow(false);
	}

	static void mushroom(Mesh m, double t, int c) {
		m.ring(8, 0, 6.6, 18, WHITE).tube(8, 9.6, 6.6, 5.6, 18, c).tube(9.6, 11.4, 5.6, 3.6, 18, c).tube(11.4, 12.4, 3.6, 0, 18, c);
		m.sphere(0, 12.2, 0, 1, WHITE).sphere(3.8, 10.6, -2.6, 0.9, WHITE).sphere(-4.2, 10, -2.4, 1, WHITE).sphere(-1.2, 10.8, 4, 0.9, WHITE);
	}

	static void angelHalo(Mesh m, double t, int c) {
		m.push().move(0, 11.6 + Math.sin(t * 2) * 0.4, 0).glow(true).torus(3.8, 0.9, 22, c).glow(false).pop();
	}

	// ---- masks ----

	static void glasses(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().move(side * 2.2, 4.2, -4.75);
			m.box(-1.7, 0.9, 0, 3.4, 0.4, 0.3, c).box(-1.7, -1.1, 0, 3.4, 0.4, 0.3, c).box(-1.7, -1.1, 0, 0.4, 2.4, 0.3, c).box(1.3, -1.1, 0, 0.4, 2.4, 0.3, c);
			m.pop();
		}
		m.box(-0.6, 4.6, -4.75, 1.2, 0.4, 0.3, c).box(-4.5, 4.8, -4.6, 0.3, 0.4, 6, c).box(4.2, 4.8, -4.6, 0.3, 0.4, 6, c);
	}

	static void visor(Mesh m, double t, int c) {
		m.glow(true).box(-4.6, 3.4, -4.9, 9.2, 2.2, 0.4, c).box(-4.75, 3.4, -4.8, 0.4, 2.2, 5, shade(c, 0.8)).box(4.35, 3.4, -4.8, 0.4, 2.2, 5, shade(c, 0.8));
		double x = Math.sin(t * 2.4) * 3.6;
		m.box(x - 0.5, 3.6, -5.05, 1, 1.8, 0.2, WHITE).glow(false);
	}

	static void moustache(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			m.limb(v(0, 2.4, -4.8), v(2.4, 1.6, -4.9), 1.4, 1, c).limb(v(2.4, 1.6, -4.9), v(3.8, 2.8, -4.8), 1, 0.2, c);
			m.pop();
		}
	}

	static void clownNose(Mesh m, double t, int c) {
		m.sphere(0, 2.8, -4.9, 1.2, c).sphere(-0.4, 3.3, -5.9, 0.3, WHITE);
	}

	static void foxMask(Mesh m, double t, int c) {
		m.box(-4.4, 1.6, -4.7, 8.8, 5.4, 0.5, WHITE);
		for (int side = -1; side <= 1; side += 2) {
			m.tri(v(side * 4.4, 7, -4.75), v(side * 1.4, 7, -4.75), v(side * 3.8, 10.4, -4.75), c);
			m.tri(v(side * 3.4, 4.9, -4.8), v(side * 0.9, 4.2, -4.8), v(side * 3.2, 3.9, -4.8), DARK);
			m.tri(v(side * 4.4, 3.4, -4.8), v(side * 2.4, 2.4, -4.8), v(side * 4.4, 1.6, -4.8), c);
		}
		m.limb(v(0, 2.8, -4.7), v(0, 2, -6.2), 2, 0.6, WHITE).sphere(0, 2.1, -6.3, 0.5, DARK);
	}

	// ---- bodywear ----

	static void backpack(Mesh m, double t, int c) {
		m.box(-3.6, -10.5, 2.1, 7.2, 9, 3.4, c).box(-2.8, -9.8, 5.5, 5.6, 3.8, 1, shade(c, 0.82)).box(-3.8, -3.2, 2.2, 7.6, 2, 3.8, shade(c, 1.15));
		m.box(-0.6, -3.6, 6, 1.2, 1.6, 0.3, GOLD);
		for (int side = -1; side <= 1; side += 2) m.box(side * 2.8 - 0.6, -9, -2.4, 1.2, 9.2, 0.3, shade(c, 0.7));
	}

	static void greatSword(Mesh m, double t, int c) {
		m.push().move(0, -6, 2.9).turnZ(0.75);
		m.box(-1.3, -5, 0, 2.6, 13, 0.8, c).tri(v(-1.3, 8, 0.4), v(1.3, 8, 0.4), v(0, 11, 0.4), c);
		m.box(-0.25, -4.5, -0.15, 0.5, 12, 1.1, shade(c, 1.4));
		m.box(-3, -6, -0.2, 6, 1.1, 1.2, GOLD).box(-0.6, -9.4, 0, 1.2, 3.4, 0.8, 0xFF5A3A22).sphere(0, -10, 0.4, 0.9, GOLD);
		m.pop();
	}

	static void shield(Mesh m, double t, int c) {
		m.fan(3, c, -4, -1.5, 4, -1.5, 4, -7, 0, -11.5, -4, -7).fan(3.2, shade(c, 1.35), -2.6, -2.8, 2.6, -2.8, 2.6, -6.6, 0, -9.4, -2.6, -6.6);
		m.push().move(0, -5.6, 3.5);
		Models.star(m, 2, GOLD);
		m.pop();
	}

	static void jetpack(Mesh m, double t, int c) {
		m.box(-2, -9, 2.1, 4, 7, 1.4, DARK);
		for (int side = -1; side <= 1; side += 2) {
			m.push().move(side * 2.4, 0, 4.4).tube(-9, -2, 1.6, 1.6, 10, c).tube(-2, -0.4, 1.6, 0, 10, shade(c, 1.2)).ring(-9, 0, 1.6, 10, DARK);
			double flame = 3 + Math.sin(t * 20 + side) * 0.9;
			m.glow(true).tube(-9 - flame, -9, 0, 1.2, 8, 0xFFFF8A1F).tube(-9 - flame * 0.55, -9, 0, 0.7, 8, 0xFFFFE27A).glow(false).pop();
		}
	}

	static void bowTie(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) m.tri(v(0, -1.4, -2.3), v(side * 2.8, 0, -2.3), v(side * 2.8, -2.8, -2.3), c);
		m.box(-0.6, -2, -2.6, 1.2, 1.2, 0.5, shade(c, 0.8));
	}

	// ---- pets ----

	static void slime(Mesh m, double t, int c) {
		Models.float_(m, t);
		double s = 1 + Math.sin(t * 4) * 0.08;
		m.box(-2.8 * s, -2.4, -2.8 * s, 5.6 * s, 5 / s, 5.6 * s, c);
		Models.eyes(m, 1.2, 0, -2.9 * s, 0.9);
		m.box(-0.5, -1.2, -2.95 * s, 1, 0.4, 0.2, DARK);
	}

	static void ghost(Mesh m, double t, int c) {
		Models.float_(m, t);
		m.glow(true).sphere(0, 1, 0, 2.8, c).tube(-2.4, 1, 3, 2.8, 12, c);
		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3;
			m.limb(v(Math.cos(a) * 2.1, -2.2, Math.sin(a) * 2.1), v(Math.cos(a) * 2.3, -4.2 + Math.sin(t * 5 + i) * 0.6, Math.sin(a) * 2.3), 1.9, 0, c);
		}
		m.glow(false);
		Models.eyes(m, 1, 0.8, -3.05, 0.9);
	}

	static void bee(Mesh m, double t, int c) {
		Models.float_(m, t * 1.6);
		m.box(-2, -1.6, -2.6, 4, 3.6, 1.8, c).box(-2.05, -1.65, -0.8, 4.1, 3.7, 1.2, DARK).box(-2, -1.6, 0.4, 4, 3.6, 1.4, c).box(-1.6, -1.2, 1.8, 3.2, 2.8, 1, DARK);
		Models.eyes(m, 0.9, 0, -2.75, 0.7);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(1, 2, -0.4).turnZ(0.3 + Math.sin(t * 30) * 0.5).box(0, 0, -1, 3.6, 0.2, 2, 0xFFDDEEFF).pop();
			m.limb(v(side * 0.9, 2, -2.2), v(side * 1.6, 3.8, -3), 0.25, 0.25, DARK);
		}
	}

	static void bird(Mesh m, double t, int c) {
		Models.float_(m, t * 1.3);
		m.sphere(0, -0.6, 0.4, 2.2, c).sphere(0, 2, -0.6, 1.7, c).sphere(0, -1, -0.5, 1.6, WHITE);
		Models.eyes(m, 0.8, 2.1, -2.35, 0.6);
		m.limb(v(0, 1.7, -2), v(0, 1.4, -3.8), 1.2, 0, 0xFFF2A33A);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(1.8, 0, 0.4).turnZ(Math.sin(t * 9) * 0.6).fan(0, shade(c, 0.8), 0, 0.8, 3.8, 0.6, 3, -1, 0, -1).pop();
		}
		m.limb(v(0, -0.8, 2.2), v(0, 0, 4.8), 1.4, 0.4, shade(c, 0.8));
	}

	static void drone(Mesh m, double t, int c) {
		Models.float_(m, t);
		m.box(-2, -1, -2, 4, 2, 4, 0xFF8C93A6).glow(true).sphere(0, 0, -2.2, 0.9, c).glow(false);
		for (int x = -1; x <= 1; x += 2) {
			for (int z = -1; z <= 1; z += 2) {
				m.limb(v(x * 1.6, 0.6, z * 1.6), v(x * 3.8, 1.2, z * 3.8), 0.5, 0.5, DARK);
				m.push().move(x * 3.8, 1.7, z * 3.8).turnY(t * 25).box(-1.8, 0, -0.25, 3.6, 0.15, 0.5, WHITE).pop();
			}
		}
	}

	// ---- auras and particles ----

	static void hearts(Mesh m, double t, int c) {
		Models.drift(m, t, 11, i -> m.fan(0, i % 3 == 0 ? 0xFFFF9BC0 : c, 0, -1.4, 1.6, 0.3, 1.4, 1.3, 0.7, 1.5, 0, 0.8, -0.7, 1.5, -1.4, 1.3, -1.6, 0.3));
	}

	static void snow(Mesh m, double t, int c) {
		Models.drift(m, -t * 0.5 + 500, 20, i -> {
			for (int k = 0; k < 3; k++) m.push().turnZ(k * Math.PI / 3).box(-1, -0.12, 0, 2, 0.24, 0.2, c).pop();
		});
	}

	static void embers(Mesh m, double t, int c) {
		Models.drift(m, t * 1.5, 22, i -> m.gem(0, 0, 0, 0.5, 1.8, i % 3 == 0 ? 0xFFFFD23F : c));
	}

	static void leaves(Mesh m, double t, int c) {
		Models.drift(m, -t * 0.7 + 500, 16, i -> m.fan(0, shade(c, 1 + (i % 3) * 0.25), 0, 1.8, -1, 0.4, 0, -1.6, 1, 0.4));
	}

	static void rainbowRing(Mesh m, double t, int c) {
		int[] colors = {0xFFE0445A, 0xFFF27C2E, 0xFFF2C14E, 0xFF3FBF6A, 0xFF4F8DF7, 0xFF9D6BFF};
		m.glow(true);
		for (int i = 0; i < 18; i++) {
			double a = t * 1.2 + i * Math.PI / 9;
			m.sphere(Math.cos(a) * 10, -22.5 + Math.sin(t * 3 + i) * 0.8, Math.sin(a) * 10, 0.9, colors[i % 6]);
		}
		m.glow(false);
	}

	static void orbs(Mesh m, double t, int c) {
		m.glow(true);
		for (int k = 0; k < 3; k++) {
			for (int i = 0; i < 5; i++) {
				double a = t * 2.4 + k * Math.PI * 2 / 3 - i * 0.22;
				m.sphere(Math.cos(a) * 9.5, -10 + Math.sin(t * 1.5 + k * 2) * 7, Math.sin(a) * 9.5, 1.3 - i * 0.22, shade(c, 1 - i * 0.1));
			}
		}
		m.glow(false);
	}

	private MoreModels() {
	}
}
