package dev.cadencia.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cadencia.compat.entity_model_features.AnimationResults;
import dev.cadencia.compat.entity_model_features.AnimationVariables;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.animation.math.asm.ASMAnimationHandler;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

@Mixin(value = ASMAnimationHandler.class, remap = false)
public abstract class ASMAnimationHandlerMixin {
	/** Puts the last result for that creature in the model, without working it out. The mod uses it for those that are far. */
	@Shadow
	abstract void animateInnerLOD(EMFEntityRenderState state);

	@WrapMethod(method = "animateInnerNoLOD")
	private void cadencia$once(final @Nullable EMFEntityRenderState state, final Operation<Void> original) {
		AnimationResults results = AnimationResults.of(state);
		if (results == null || !results.applyAgain(this, () -> this.animateInnerLOD(state))) {
			AnimationVariables.during(state, () -> original.call(state));
		}
	}

	@ModifyExpressionValue(method = "animateInnerNoLOD", at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"))
	private Object cadencia$remember(final Object values, final @Local(argsOnly = true) @Nullable EMFEntityRenderState state) {
		AnimationResults results = AnimationResults.of(state);
		if (results != null) {
			results.remember(this, values);
		}

		return values;
	}

	@ModifyExpressionValue(method = "animateInnerLOD", at = @At(value = "INVOKE",
		target = "Ltraben/entity_texture_features/utils/ETFLruCache;get(Ljava/lang/Object;)Ljava/lang/Object;"))
	private @Nullable Object cadencia$ofThisView(final @Nullable Object last) {
		Object applied = AnimationResults.applied();
		return applied == null ? last : applied;
	}
}
