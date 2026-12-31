package dev.cadencia.compat.entity_model_features.mixin;

import dev.cadencia.compat.entity_model_features.AnimationResults;
import dev.cadencia.compat.entity_model_features.HoldsAnimationResults;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import traben.entity_model_features.models.animation.state.EMFEntityRenderStateViaReference;

@Mixin(value = EMFEntityRenderStateViaReference.class, remap = false)
public abstract class EMFEntityRenderStateViaReferenceMixin implements HoldsAnimationResults {
	@Unique
	private @Nullable AnimationResults cadencia$results;

	@Override
	public AnimationResults cadencia$results() {
		if (this.cadencia$results == null) {
			this.cadencia$results = new AnimationResults();
		}

		return this.cadencia$results;
	}
}
