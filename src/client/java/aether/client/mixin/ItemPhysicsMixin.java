package aether.client.mixin;

import aether.client.AetherClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped items lie flat instead of spinning in the air. */
@Mixin(ItemEntityRenderer.class)
public class ItemPhysicsMixin {
	@Unique
	private final RandomSource aether$random = RandomSource.create();

	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
			at = @At("HEAD"), cancellable = true)
	private void aether$lie(ItemEntityRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		boolean flat = AetherClient.module("items2d").enabled;
		if (!flat && !AetherClient.module("itemphysics").enabled) return;
		ci.cancel();
		if (state.item.isEmpty()) return;
		poses.pushPose();
		if (flat) {
			// A thin picture that always faces you.
			poses.translate(0, 0.15f, 0);
			poses.mulPose(camera.orientation);
			poses.scale(1, 1, 0.02f);
		} else {
			poses.translate(0, 0.03f, 0);
			poses.mulPose(Axis.YP.rotation(state.bobOffset));
			poses.mulPose(Axis.XP.rotationDegrees(90));
		}
		ItemEntityRenderer.submitMultipleFromCount(poses, collector, state.lightCoords, state, aether$random);
		poses.popPose();
	}
}
