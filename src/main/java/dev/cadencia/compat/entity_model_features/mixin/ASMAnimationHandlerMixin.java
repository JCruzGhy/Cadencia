package dev.cadencia.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.compat.entity_model_features.AnimationVariables;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import traben.entity_model_features.models.animation.math.asm.ASMAnimationHandler;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

@Mixin(value = ASMAnimationHandler.class, remap = false)
public abstract class ASMAnimationHandlerMixin {
	@WrapMethod(method = "animateInnerNoLOD")
	private void cadencia$withItsVariables(final @Nullable EMFEntityRenderState state, final Operation<Void> original) {
		AnimationVariables.during(state, () -> original.call(state));
	}
}
