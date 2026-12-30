package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cadencia.profile.Frames;
import dev.cadencia.render.OrderedIndices;
import it.unimi.dsi.fastutil.floats.FloatList;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TranslucentFeatureRenderPhase.class)
public abstract class TranslucentPhaseMixin {
	@Unique
	private static final OrderedIndices cadencia$indices = new OrderedIndices();
	@Unique
	private static final boolean cadencia$reuse = !Boolean.getBoolean("cadencia.disableReuse");
	@Shadow
	@Final
	private FloatList distances;

	@WrapOperation(method = "sortInto", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;sortIndices()[I"))
	private int[] cadencia$alreadySorted(final TranslucentFeatureRenderPhase phase, final Operation<int[]> original) {
		int[] ordered = cadencia$reuse ? cadencia$indices.forDistances(this.distances) : null;
		if (ordered == null) {
			return original.call(phase);
		}

		if (Frames.ENABLED) {
			Frames.reused(ordered.length);
		}

		return ordered;
	}
}
