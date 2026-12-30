package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.compat.FastItems;
import dev.cadencia.compat.ShadowPass;
import dev.cadencia.item.ItemView;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.ItemCounts;
import dev.cadencia.profile.Stage;
import java.util.List;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemFeatureRendererMixin extends RenderTypeFeatureRenderer<ItemFeatureRenderer.Submit> {
	/** Those of the item that is being written, if it is not written at once. */
	@Unique
	private @Nullable List<BakedQuad> cadencia$enough;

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

	@WrapMethod(method = "prepareMainSubmit")
	private void cadencia$writeTogether(final ItemFeatureRenderer.Submit submit, final Operation<Void> original) {
		List<BakedQuad> quads = ItemView.choose(submit);
		if (Frames.ENABLED) {
			(ShadowPass.isActive() ? ItemCounts.SHADOWS : ItemCounts.PICTURE).add(quads.size());
		}

		if (!FastItems.write(submit, quads, this::getVertexBuilder)) {
			this.cadencia$enough = quads;
			original.call(submit);
			this.cadencia$enough = null;
		}
	}

	@ModifyExpressionValue(method = "prepareMainSubmit", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;quads()Ljava/util/List;"))
	private List<BakedQuad> cadencia$enoughFaces(final List<BakedQuad> all) {
		return this.cadencia$enough == null ? all : this.cadencia$enough;
	}
}
