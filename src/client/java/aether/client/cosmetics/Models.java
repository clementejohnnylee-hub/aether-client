package aether.client.cosmetics;

import static aether.client.cosmetics.Mesh.shade;
import static aether.client.cosmetics.Mesh.v;

/** Aether's cosmetic models. t is time in seconds, c the chosen colour. */
final class Models {
	// ---- wings ----

	static void phoenix(Mesh m, double t, int c) {
		m.glow(true);
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 2.8, 0.36);
			for (int i = 0; i < 11; i++) {
				double f = i / 10.0;
				double x = 1.5 + f * 15, y = 1 + Math.sin(f * 2.7) * 7;
				double lick = Math.sin(t * 6 - i * 0.7) * 0.09;
				feather(m, x, y, 0.3 + i * 0.02, -1.6 + f * 1.4 + lick, 7 + f * 10, 2.4, c);
				feather(m, x, y, 0.1 - i * 0.02, -1.5 + f * 1.2 + lick, 4 + f * 5, 1.6, 0xFFFFD23F);
			}
			m.limb(v(0, 0, 0), v(8, 7.5, 0), 2, 1.3, 0xFFFFF1B0).limb(v(8, 7.5, 0), v(16.5, 4, 0), 1.3, 0.4, 0xFFFFF1B0);
			m.pop();
		}
		m.glow(false);
	}

	static void frost(Mesh m, double t, int c) {
		m.glow(true);
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 1.6, 0.24);
			double[] elbow = v(7, 7, 0);
			m.limb(v(0, 0, 0), elbow, 1.6, 1.2, 0xFFFFFFFF);
			double[][] tips = {v(19, 13, 0), v(20, 4, 0), v(15, -4, 0), v(8, -9, 0), v(2, -6, 0)};
			for (int i = 0; i < tips.length; i++) {
				m.limb(elbow, tips[i], 1.5, 0, i % 2 == 0 ? c : 0xFFFFFFFF);
				if (i + 1 < tips.length) m.tri(elbow, v(tips[i][0] * 0.7 + 2, tips[i][1] * 0.7 + 2, 0.1), tips[i + 1], shade(c, 0.75 + i * 0.08));
			}
			m.pop();
		}
		m.glow(false);
	}

	static void fairy(Mesh m, double t, int c) {
		m.glow(true);
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			m.mirror(side).move(0.6, -4, 2.6).turnY(-0.5 - Math.sin(t * 7) * 0.4);
			m.fan(0, c, 0, 0, 3, 8, 9, 14, 13, 13, 12, 8, 7, 3);
			m.fan(0, shade(c, 1.35), 0, -1, 7, -1, 10, -5, 8, -8, 4, -6);
			for (double[] tip : new double[][] {{12, 12.6}, {9.5, -6.4}, {10, 5}}) {
				m.limb(v(0, 0, -0.2), v(tip[0], tip[1], -0.2), 0.35, 0.1, 0xFFFFFFFF);
				m.sphere(tip[0], tip[1], -0.2, 0.5, 0xFFFFFFFF);
			}
			m.pop();
		}
		m.glow(false);
	}

	static void voidWings(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 1.5, 0.3);
			double[] elbow = v(8, 9, 0.5);
			double[][] tips = {v(20, 15, 1), v(19, 2, 0.8), v(12, -8, 0.5), v(2, -8, 0.2)};
			membrane(m, elbow, tips, 0xFF120B20);
			m.limb(v(0, 0, 0), elbow, 2, 1.5, 0xFF07050C);
			m.glow(true);
			for (double[] tip : tips) m.limb(elbow, tip, 0.5, 0.2, c);
			for (int i = 0; i < 5; i++) {
				double a = t * 1.3 + i * 1.7;
				m.gem(10 + Math.cos(a) * 6, 2 + Math.sin(a * 1.3) * 7, -0.6, 0.4, 1.4, c);
			}
			m.glow(false).pop();
		}
	}

	// ---- hats ----

	static void horns(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			double[] a = v(2.6, 8, -2), b = v(4.6, 10.4, -2.4), d = v(5, 12.6, -1.6), e = v(4.2, 14.4, -0.4);
			m.limb(a, b, 2, 1.5, c).limb(b, d, 1.5, 0.9, shade(c, 1.15)).limb(d, e, 0.9, 0, shade(c, 1.35));
			m.pop();
		}
	}

	static void antlers(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			double[] base = v(2.5, 8, 0), fork = v(4.5, 11.5, 0), top = v(7.5, 14, -0.5);
			m.limb(base, fork, 1.3, 1.1, c).limb(fork, top, 1.1, 0.8, c).limb(top, v(8, 16.5, -1), 0.8, 0, shade(c, 1.2));
			m.limb(fork, v(3.8, 14.8, -0.8), 0.9, 0, shade(c, 1.2)).limb(top, v(10.2, 14.8, -0.5), 0.8, 0, shade(c, 1.2));
			m.pop();
		}
	}

	static void flowers(Mesh m, double t, int c) {
		m.tube(7.6, 8.6, 4.9, 4.9, 16, 0xFF3F8F4A);
		int[] petals = {c, 0xFFFFF1F5, 0xFFFFD166};
		for (int i = 0; i < 8; i++) {
			m.push().turnY(i * Math.PI / 4).move(0, 8.5 + Math.sin(t * 2 + i) * 0.12, -5);
			for (int k = 0; k < 5; k++) {
				double a = k * Math.PI * 2 / 5;
				m.sphere(Math.cos(a) * 0.9, Math.sin(a) * 0.9, 0, 0.62, petals[i % 3]);
			}
			m.sphere(0, 0, -0.4, 0.55, 0xFFF2A33A);
			m.pop();
		}
	}

	static void pirate(Mesh m, double t, int c) {
		m.tube(8, 8.6, 6.4, 6.4, 18, c).ring(8.6, 0, 6.4, 18, shade(c, 1.2)).box(-3.8, 8.6, -3.8, 7.6, 3.2, 7.6, c);
		for (int face = -1; face <= 1; face += 2) {
			double z = face * 4.6;
			m.fan(z, shade(c, 0.85), -6.4, 8.4, 6.4, 8.4, 5, 11, 1.8, 13.4, -1.8, 13.4, -5, 11);
			m.fan(z + face * 0.08, 0xFFF2C14E, -6.4, 8.4, 6.4, 8.4, 6.3, 9, -6.3, 9);
		}
		m.sphere(0, 11.4, -4.9, 1.1, 0xFFF4F1EA).box(-0.7, 9.9, -5.1, 1.4, 0.7, 0.4, 0xFFF4F1EA);
	}

	static void viking(Mesh m, double t, int c) {
		m.box(-4.6, 6.4, -4.6, 9.2, 2.4, 9.2, c).box(-3.6, 8.8, -3.6, 7.2, 1.4, 7.2, shade(c, 1.1)).box(-4.75, 6.2, -4.75, 9.5, 0.9, 9.5, 0xFFC9A465);
		m.box(-0.6, 3.4, -4.85, 1.2, 3.4, 0.5, shade(c, 1.2));
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			m.limb(v(4.4, 7.6, 0), v(8, 8.6, 0), 2.2, 1.6, 0xFFF0E6D2).limb(v(8, 8.6, 0), v(9.2, 12.4, -0.6), 1.6, 0, 0xFFF0E6D2);
			m.pop();
		}
	}

	static void propeller(Mesh m, double t, int c) {
		m.box(-4.4, 7.4, -4.4, 8.8, 1.6, 8.8, c).box(-3.4, 9, -3.4, 6.8, 1.2, 6.8, 0xFFFFD166).box(-3, 7.4, -6.6, 6, 0.6, 2.4, shade(c, 0.8));
		m.box(-0.25, 10.2, -0.25, 0.5, 2.2, 0.5, 0xFF454B5C);
		m.push().move(0, 12.5, 0).turnY(t * 14);
		m.box(-4.4, -0.15, -0.8, 4.4, 0.3, 1.6, 0xFFE0445A).box(0, -0.15, -0.8, 4.4, 0.3, 1.6, 0xFF4F8DF7);
		m.sphere(0, 0.2, 0, 0.7, 0xFFFFD166).pop();
	}

	// ---- face and halo ----

	static void ninja(Mesh m, double t, int c) {
		m.box(-4.4, -0.1, -4.5, 8.8, 3.6, 0.5, c).box(-4.5, -0.1, -4.4, 0.5, 3.6, 8.8, c).box(4, -0.1, -4.4, 0.5, 3.6, 8.8, c).box(-4.4, -0.1, 4, 8.8, 3.6, 0.5, c);
		m.box(-4.45, 6, -4.55, 8.9, 1.6, 0.4, shade(c, 1.4));
		m.box(-1.4, 6.2, -4.75, 2.8, 1.2, 0.3, 0xFFC7CCD8);
	}

	static void fireHalo(Mesh m, double t, int c) {
		m.push().move(0, 12.5 + Math.sin(t * 2) * 0.4, 0).glow(true).torus(4, 0.7, 20, c);
		for (int i = 0; i < 9; i++) {
			double a = i * Math.PI * 2 / 9 + t;
			double h = 2 + Math.sin(t * 9 + i * 2) * 0.8;
			m.gem(Math.cos(a) * 4, h / 2, Math.sin(a) * 4, 0.7, h, i % 2 == 0 ? c : 0xFFFFD23F);
		}
		m.glow(false).pop();
	}

	// ---- back ----

	static void katana(Mesh m, double t, int c) {
		m.push().move(0, -5.5, 3).turnZ(-0.75);
		m.limb(v(0, -7, 0), v(0.9, 9.5, 0), 1.3, 0.9, 0xFF17151F);
		m.box(-1.4, -7.4, -0.8, 2.8, 0.6, 1.6, 0xFFC9A465);
		m.limb(v(0, -7.4, 0), v(-0.2, -11.5, 0), 1, 1, shade(c, 0.9));
		for (int i = 0; i < 3; i++) m.box(-0.75, -11 + i * 1.3, -0.65, 1.3, 0.45, 1.3, 0xFF17151F);
		m.limb(v(0.2, -3, 0.9), v(1.8 + Math.sin(t * 2.5) * 0.6, -6.5, 1.4), 0.5, 0.35, c);
		m.pop();
	}

	static void tail(Mesh m, double t, int c) {
		double[] last = v(0, -10.5, 2);
		for (int i = 1; i <= 8; i++) {
			double f = i / 8.0;
			double[] next = v(Math.sin(t * 2 - f * 3) * 3 * f, -10.5 - Math.sin(f * 2.4) * 9, 2 + f * 14);
			m.limb(last, next, 3.4 * (1 - f) + 0.9, 3.4 * (1 - f) + 0.5, c);
			if (i < 8) m.limb(next, v(next[0], next[1] + 2.4 * (1 - f) + 0.8, next[2]), 0.8, 0, 0xFFF0E6D2);
			last = next;
		}
	}

	static void guitar(Mesh m, double t, int c) {
		m.push().move(0, -7, 2.9).turnZ(0.7);
		m.sphere(0, -2.4, 0.4, 3, c).sphere(0, 1.2, 0.4, 2.3, c);
		m.box(-0.6, 2.4, 0, 1.2, 8, 0.9, 0xFF5A3A22).box(-1, 10.2, -0.1, 2, 2.2, 1.1, 0xFF23212E);
		m.sphere(0, -1, 3.2, 0.9, 0xFF1A1418).box(-1.3, -4, 3.3, 2.6, 0.6, 0.4, 0xFF1A1418);
		m.box(-0.35, -4, 3.6, 0.15, 14, 0.1, 0xFFE9E2D0).box(0.2, -4, 3.6, 0.15, 14, 0.1, 0xFFE9E2D0);
		m.pop();
	}

	// ---- particles ----

	static void notes(Mesh m, double t, int c) {
		drift(m, t, 11, i -> {
			int color = i % 3 == 0 ? 0xFF39E8FF : i % 3 == 1 ? 0xFFFFD166 : c;
			m.sphere(-0.6, -1.2, 0, 0.9, color).box(0, -1.2, -0.15, 0.35, 3.2, 0.3, color).box(0.3, 1.4, -0.15, 1.3, 0.6, 0.3, color);
		});
	}

	static void petals(Mesh m, double t, int c) {
		drift(m, -t * 0.6 + 500, 18, i -> m.fan(0, i % 4 == 0 ? 0xFFFFF1F5 : c, 0, 1.6, -0.9, 0.5, -0.5, -1, 0, -0.6, 0.5, -1, 0.9, 0.5));
	}

	static void bubbles(Mesh m, double t, int c) {
		drift(m, t, 14, i -> {
			m.torus(0.7 + i % 3 * 0.35, 0.2, 10, c);
			m.sphere(-0.3, 0.3, 0, 0.22, 0xFFFFFFFF);
		});
	}

	static void bolts(Mesh m, double t, int c) {
		drift(m, t * 2, 12, i -> m.fan(0, i % 3 == 0 ? 0xFFFFFFFF : c, 0.4, 2.4, -0.9, -0.1, 0, -0.1, -0.5, -2.4, 0.9, 0.3, 0, 0.3));
	}

	// ---- pets ----

	static void axolotl(Mesh m, double t, int c) {
		float_(m, t);
		m.box(-2.8, -1.4, -3, 5.6, 3.6, 3, c).box(-1.7, -1.2, 0, 3.4, 2.8, 3.6, shade(c, 0.95));
		eyes(m, 1.5, -0.1, -3.15, 0.7);
		m.box(-0.8, -0.9, -3.1, 1.6, 0.3, 0.2, 0xFF6B2A3A);
		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 3; i++) {
				m.limb(v(side * 2.6, 1.6 - i * 1.1, -1), v(side * (4.6 + Math.sin(t * 3 + i) * 0.4), 3 - i * 1.6, -0.6), 0.8, 0.3, 0xFFE8467A);
			}
			m.box(side * 2 - 0.4, -2.4, 0.4, 0.8, 1.2, 1, shade(c, 0.85));
		}
		m.limb(v(0, 0.2, 3.4), v(Math.sin(t * 4) * 1.5, 0.4, 7), 2.4, 0.3, shade(c, 0.9));
	}

	static void penguin(Mesh m, double t, int c) {
		float_(m, t);
		m.sphere(0, -0.6, 0, 2.8, c).sphere(0, 2.6, 0, 2.2, c).sphere(0, -0.8, -1.2, 2.1, 0xFFF4F1EA);
		eyes(m, 0.9, 2.8, -2.25, 0.6);
		m.tri(v(-0.6, 2.4, -2.1), v(0.6, 2.4, -2.1), v(0, 1.9, -3.4), 0xFFF2A33A);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(2.5, 0.6, 0).turnZ(0.35 + Math.sin(t * 5) * 0.3).box(0, -2.6, -0.8, 0.7, 2.8, 1.6, c).pop();
			m.box(side * 1.1 - 0.7, -3.9, -1.8, 1.4, 0.6, 2, 0xFFF2A33A);
		}
	}

	static void cat(Mesh m, double t, int c) {
		float_(m, t);
		m.box(-1.8, -2.2, -0.6, 3.6, 3, 4, c).box(-2.3, 0.4, -3, 4.6, 3.4, 3.2, c);
		for (int side = -1; side <= 1; side += 2) {
			m.tri(v(side * 2.3, 3.8, -2), v(side * 0.8, 3.8, -2), v(side * 2.1, 5.8, -1.8), c);
			m.box(side * 1.2 - 0.5, -3.2, -0.4, 1, 1.2, 1, 0xFFF4F1EA);
			for (int i = 0; i < 2; i++) m.limb(v(side * 1.2, 1.4 - i * 0.5, -3.1), v(side * 3.6, 1.7 - i * 0.9, -3), 0.12, 0.08, 0xFFF4F1EA);
		}
		eyes(m, 1.1, 1.8, -3.15, 0.8);
		m.box(-0.35, 1.2, -3.15, 0.7, 0.5, 0.2, 0xFFFF8FAB);
		double wag = Math.sin(t * 2.6) * 1.6;
		m.limb(v(0, -0.6, 3.2), v(wag * 0.5, 1.2, 5.4), 1, 0.9, c).limb(v(wag * 0.5, 1.2, 5.4), v(wag, 4, 5.6), 0.9, 0.7, c);
	}

	static void ufo(Mesh m, double t, int c) {
		float_(m, t);
		m.push().turnZ(Math.sin(t * 1.4) * 0.15);
		m.tube(-1, 0, 2.4, 4.8, 18, 0xFF8C93A6).tube(0, 1, 4.8, 2.4, 18, 0xFFC7CCD8).ring(-1, 0, 2.4, 18, 0xFF454B5C);
		m.glow(true).sphere(0, 1.4, 0, 1.9, c);
		for (int i = 0; i < 8; i++) {
			double a = t * 3 + i * Math.PI / 4;
			m.sphere(Math.cos(a) * 4.6, 0, Math.sin(a) * 4.6, 0.45, i % 2 == 0 ? 0xFFFFD166 : c);
		}
		m.glow(false).pop();
	}

	// ---- auras ----

	static void frostRing(Mesh m, double t, int c) {
		m.glow(true);
		m.push().move(0, -23.6, 0).turnY(-t * 0.5).ring(0, 10, 10.8, 36, c).pop();
		for (int i = 0; i < 12; i++) {
			double a = t * 0.5 + i * Math.PI / 6;
			double h = 3 + (i % 3) * 1.6 + Math.sin(t * 2 + i) * 0.6;
			m.gem(Math.cos(a) * 10.4, -23.6 + h / 2, Math.sin(a) * 10.4, 0.9, h, i % 2 == 0 ? c : 0xFFFFFFFF);
		}
		m.glow(false);
	}

	static void starOrbit(Mesh m, double t, int c) {
		m.glow(true);
		for (int i = 0; i < 10; i++) {
			double a = t * 1.8 + i * Math.PI / 5;
			m.push().move(Math.cos(a) * 10, -12 + Math.sin(a * 2 + t) * 5, Math.sin(a) * 10).turnY(t * 3 + i);
			star(m, 1.4, i % 3 == 0 ? 0xFFFFFFFF : c);
			m.pop();
		}
		m.glow(false);
	}

	/** One feather hanging from a point, pointing along angle (radians, 0 = straight out). */
	static void feather(Mesh m, double x, double y, double z, double angle, double length, double width, int color) {
		m.push().move(x, y, z).turnZ(angle);
		double w = width / 2;
		m.fan(0, color, 0, w * 0.6, length * 0.55, w, length * 0.86, w * 0.7, length, 0, length * 0.86, -w * 0.6, length * 0.45, -w, 0, -w * 0.6);
		m.fan(0.06, shade(color, 0.78), 0, 0.12, length * 0.85, 0.12, length * 0.85, -0.12, 0, -0.12);
		m.pop();
	}

	static void shoulder(Mesh m, int side, double t, double speed, double reach) {
		m.mirror(side).move(1.2, -3, 2.4).turnY(-0.42 - Math.sin(t * speed) * reach);
	}

	static void membrane(Mesh m, double[] elbow, double[][] tips, int skin) {
		for (int i = 0; i + 1 < tips.length; i++) {
			double[] a = tips[i], b = tips[i + 1];
			// A dip between two fingers gives the scalloped edge.
			double[] mid = v((a[0] + b[0]) / 2 * 0.82 + elbow[0] * 0.18, (a[1] + b[1]) / 2 * 0.82 + elbow[1] * 0.18, (a[2] + b[2]) / 2);
			m.tri(elbow, a, mid, shade(skin, 1 - i * 0.07));
			m.tri(elbow, mid, b, shade(skin, 0.88 - i * 0.07));
		}
	}

	static void star(Mesh m, double r, int color) {
		for (int i = 0; i < 5; i++) {
			double a = Math.PI / 2 + i * Math.PI * 2 / 5, l = a - Math.PI / 5, n = a + Math.PI / 5;
			m.quad(v(0, 0, 0), v(Math.cos(l) * r * 0.45, Math.sin(l) * r * 0.45, 0), v(Math.cos(a) * r, Math.sin(a) * r, 0),
					v(Math.cos(n) * r * 0.45, Math.sin(n) * r * 0.45, 0), color);
		}
	}

	static void drift(Mesh m, double t, int count, java.util.function.IntConsumer shape) {
		m.glow(true);
		for (int i = 0; i < count; i++) {
			double life = (t * 0.35 + i * 0.618) % 1;
			double a = i * 2.4 + t * 0.5;
			double r = 8 + (i * 5 % 7);
			m.push().move(Math.cos(a) * r, -22 + life * 32, Math.sin(a) * r).turnY(t * 1.5 + i);
			m.size(Math.sin(life * Math.PI));
			shape.accept(i);
			m.pop();
		}
		m.glow(false);
	}

	static void float_(Mesh m, double t) {
		m.move(11.5, 3 + Math.sin(t * 2.2) * 1.2, 1.5).turnY(Math.sin(t * 0.8) * 0.3);
	}

	static void eyes(Mesh m, double spread, double y, double z, double s) {
		for (int side = -1; side <= 1; side += 2) {
			m.box(side * spread - s / 2, y, z, s, s * 1.3, 0.25, 0xFF14101C);
			m.glow(true).box(side * spread - s / 2, y + s * 0.75, z - 0.06, s * 0.4, s * 0.4, 0.1, 0xFFFFFFFF).glow(false);
		}
	}

	// ---- more wings ----

	static void onyx(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 2.0, 0.3);
			m.limb(v(0, 0, 0), v(7, 7, 0), 2, 1.5, c).limb(v(7, 7, 0), v(17, 9, 0), 1.5, 0.4, c);
			for (int i = 0; i < 8; i++) {
				double f = i / 7.0;
				double x = 2 + f * 13, y = 2 + Math.min(1, f * 2) * 5.5 + f * 1.2;
				m.fan(0.1 + i * 0.03, shade(c, 1 + (i % 2) * 0.35), x - 1.4, y, x + 1.4, y, x + 3 + f * 3, y - 9 - f * 4, x - 0.2, y - 6);
			}
			m.pop();
		}
	}

	// ---- bandanas: a band round the forehead, knotted at the back with two tails ----

	private static void band(Mesh m, double t, int c, int trim) {
		m.box(-4.5, 5, -4.55, 9, 2.1, 0.5, c).box(-4.55, 5, -4.5, 0.5, 2.1, 9, c).box(4.05, 5, -4.5, 0.5, 2.1, 9, c).box(-4.5, 5, 4.05, 9, 2.1, 0.5, c);
		if (trim != 0) {
			m.box(-4.6, 5.8, -4.65, 9.2, 0.5, 0.2, trim).box(-4.65, 5.8, -4.6, 0.2, 0.5, 9.2, trim).box(4.45, 5.8, -4.6, 0.2, 0.5, 9.2, trim).box(-4.6, 5.8, 4.45, 9.2, 0.5, 0.2, trim);
		}
		m.sphere(0, 6, 4.8, 1.1, shade(c, 0.85));
		for (int side = -1; side <= 1; side += 2) {
			double sway = Math.sin(t * 3 + side) * 0.8;
			m.limb(v(side * 0.5, 6, 4.9), v(side * 1.8 + sway, 3.6, 6.6), 1.1, 0.9, c);
			m.limb(v(side * 1.8 + sway, 3.6, 6.6), v(side * 2.4 + sway * 1.6, 0.8, 7.2), 0.9, 0.5, trim == 0 ? shade(c, 0.8) : trim);
		}
	}

	static void bandPlain(Mesh m, double t, int c) {
		band(m, t, c, 0);
	}

	static void bandStripe(Mesh m, double t, int c) {
		band(m, t, c, 0xFFF4F1EA);
	}

	static void bandGold(Mesh m, double t, int c) {
		band(m, t, c, 0xFFF2C14E);
		m.gem(0, 6, -4.9, 0.8, 1.7, 0xFFF2C14E);
	}

	static void bandStar(Mesh m, double t, int c) {
		band(m, t, c, 0);
		m.glow(true).push().move(0, 6.1, -4.85);
		star(m, 1.2, 0xFFFFFFFF);
		m.pop().glow(false);
	}

	// ---- more masks ----

	static void shades(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.box(side * 2.2 - 1.6, 3.4, -4.7, 3.2, 1.8, 0.4, c).box(side * 2.2 - 1.1, 4.4, -4.8, 0.7, 0.5, 0.15, 0xFFFFFFFF);
		}
		m.box(-4.6, 4.8, -4.75, 9.2, 0.6, 0.4, c).box(-4.6, 4.8, -4.6, 0.3, 0.5, 6, c).box(4.3, 4.8, -4.6, 0.3, 0.5, 6, c);
	}

	static void respirator(Mesh m, double t, int c) {
		m.box(-3.2, 0.4, -5.2, 6.4, 2.8, 1.2, 0xFF23212E).box(-4.5, 1.4, -4.4, 0.4, 0.7, 8.8, 0xFF23212E).box(4.1, 1.4, -4.4, 0.4, 0.7, 8.8, 0xFF23212E);
		double pulse = 0.75 + 0.25 * Math.sin(t * 3);
		m.glow(true);
		for (int side = -1; side <= 1; side += 2) m.sphere(side * 2.1, 1.8, -5.3, 0.9, shade(c, pulse));
		m.box(-0.8, 0.9, -5.35, 1.6, 0.35, 0.2, c).box(-0.8, 1.7, -5.35, 1.6, 0.35, 0.2, c).glow(false);
	}

	static void beak(Mesh m, double t, int c) {
		m.box(-4.4, 0.6, -4.55, 8.8, 5, 0.4, c);
		m.limb(v(0, 2.8, -4.6), v(0, 1.8, -8), 3, 1.6, shade(c, 0.9)).limb(v(0, 1.8, -8), v(0, -0.4, -9.6), 1.6, 0, shade(c, 0.75));
		for (int side = -1; side <= 1; side += 2) {
			m.sphere(side * 2, 4.4, -4.8, 1.1, 0xFFC9A465).glow(true).sphere(side * 2, 4.4, -5.5, 0.6, 0xFF9FE6FF).glow(false);
		}
	}

	// ---- more bodywear ----

	static void astronaut(Mesh m, double t, int c) {
		m.box(-3.8, -10, 2.1, 7.6, 9.4, 3.6, c).box(-3.3, -0.6, 2.4, 6.6, 1, 3, shade(c, 0.85));
		m.box(-2.6, -8.8, 5.7, 5.2, 4, 0.5, 0xFF23212E);
		m.glow(true);
		for (int i = 0; i < 3; i++) m.sphere(-1.4 + i * 1.4, -6, 6.3, 0.45, (int) (t * 3) % 3 == i ? 0xFF5FF2A0 : 0xFF2C5A48);
		m.glow(false);
		for (int side = -1; side <= 1; side += 2) m.push().move(side * 4.4, 0, 3.8).tube(-9, -3, 0.9, 0.9, 10, 0xFFC7CCD8).ring(-3, 0, 0.9, 10, 0xFF8C93A6).pop();
	}

	static void scarf(Mesh m, double t, int c) {
		m.box(-4.4, -1.4, -2.5, 8.8, 1.8, 5, c);
		double[] last = v(2.4, -0.6, 2.5);
		for (int i = 1; i <= 6; i++) {
			double[] next = v(2.4 + Math.sin(t * 2.5 - i * 0.6) * i * 0.3, -0.6 - i * 1.5, 2.6 + i * 1.1);
			m.limb(last, next, 2.4 - i * 0.15, 2.25 - i * 0.15, i % 2 == 0 ? 0xFFF4F1EA : c);
			last = next;
		}
	}

	// ---- balloon pet and shard aura ----

	static void balloon(Mesh m, double t, int c) {
		double x = 9 + Math.sin(t * 0.9) * 1.5, y = 13 + Math.sin(t * 1.4);
		m.limb(v(5.5, -10, 0), v(x, y - 3.6, 1), 0.2, 0.2, 0xFFE9E2D0);
		m.sphere(x, y, 1, 3.6, c).sphere(x - 1.2, y + 1.3, -1.9, 0.8, 0xFFFFFFFF);
		m.tri(v(x - 0.8, y - 4.3, 1), v(x + 0.8, y - 4.3, 1), v(x, y - 3.2, 1), shade(c, 0.8));
	}

	static void shards(Mesh m, double t, int c) {
		for (int i = 0; i < 14; i++) {
			double life = (t * 0.7 + i * 0.618) % 1;
			double a = i * 2.4 + t * 2.2;
			m.push().move(Math.cos(a) * (7 + life * 4), -22 + life * 24, Math.sin(a) * (7 + life * 4)).turnY(-a).turnZ(0.7);
			m.gem(0, 0, 0, 0.8 * (1 - life) + 0.2, 6 * (1 - life) + 1, c);
			m.pop();
		}
	}

	private Models() {
	}
}
