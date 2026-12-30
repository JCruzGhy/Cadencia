package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cadencia.compat.ShadowPass;
import dev.cadencia.item.ItemView;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.ItemCounts;
import dev.cadencia.profile.Stage;
import java.util.List;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemFeatureRendererMixin {
	@WrapMethod(method = "buildGroup")
	private void cadencia$buildGroup(final FeatureFrameContext context, final List<ItemFeatureRenderer.Submit> submits, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(context, submits);
			return;
		}

		long start = System.nanoTime();
		try {
			original.call(context, submits);
		} finally {
			Frames.record(Stage.ITEMS, start);
		}
	}

	@WrapOperation(method = "prepareMainSubmit", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;quads()Ljava/util/List;"))
	private List<BakedQuad> cadencia$enoughFaces(final ItemFeatureRenderer.Submit submit, final Operation<List<BakedQuad>> original) {
		List<BakedQuad> quads = ItemView.choose(submit, original.call(submit));
		if (Frames.ENABLED) {
			(ShadowPass.isActive() ? ItemCounts.SHADOWS : ItemCounts.PICTURE).add(quads.size());
		}

		return quads;
	}
}
