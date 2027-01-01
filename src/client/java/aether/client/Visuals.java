package aether.client;

import aether.client.mixin.GameRendererPoolMixin;
import aether.client.mixin.OverlayMixin;
import aether.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

/** Effects that repaint something the game already draws. */
public final class Visuals {
	/** The red tint the game uses on hurt mobs. */
	private static final int VANILLA_HIT = 0xB2FF0000;
	private static int painted = VANILLA_HIT;

	/** Recolours the top half of the game's hurt overlay picture. */
	public static void tick(Minecraft mc) {
		Module m = AetherClient.module("hitcolor");
		int wanted = m.enabled ? 0xB2000000 | m.setting("color").argb() & 0xFFFFFF : VANILLA_HIT;
		if (wanted == painted) return;
		var texture = ((OverlayMixin) (Object) mc.gameRenderer.overlayTexture()).aether$texture();
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) texture.getPixels().setPixel(x, y, wanted);
		}
		texture.upload();
		painted = wanted;
	}

	public static int hitPixel(Minecraft mc) {
		return ((OverlayMixin) (Object) mc.gameRenderer.overlayTexture()).aether$texture().getPixels().getPixel(0, 0);
	}

	public static PostChain blurChain() {
		String strength = AetherClient.module("motionblur").setting("strength").choice();
		return Minecraft.getInstance().getShaderManager().getPostChain(Identifier.fromNamespaceAndPath("aether", "blur_" + strength),
				LevelTargetBundle.MAIN_TARGETS);
	}

	public static void motionBlur() {
		Minecraft mc = Minecraft.getInstance();
		if (!AetherClient.module("motionblur").enabled || mc.level == null) return;
		PostChain chain = blurChain();
		if (chain != null) chain.process(mc.getMainRenderTarget(), ((GameRendererPoolMixin) mc.gameRenderer).aether$pool());
	}

	private Visuals() {
	}
}
