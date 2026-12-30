package dev.cadencia.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cadencia.compat.entity_model_features.AnimationVariables;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.animation.math.EMFMath;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

@Mixin(value = EMFMath.class, remap = false)
public abstract class EMFMathMixin {
	@WrapOperation(method = {"getEntityVariable", "setEntityVariable"}, at = @At(value = "INVOKE",
		target = "Ltraben/entity_model_features/models/animation/state/EMFEntityRenderState;variableMap()Ljava/util/Map;"))
	private static Map<String, Float> cadencia$alreadyAsked(final EMFEntityRenderState creature, final Operation<Map<String, Float>> original) {
		Map<String, Float> variables = AnimationVariables.of(creature);
		return variables == null ? original.call(creature) : variables;
	}
}
