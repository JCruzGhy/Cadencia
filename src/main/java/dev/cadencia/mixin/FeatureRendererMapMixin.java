package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FeatureRendererMap.class)
public abstract class FeatureRendererMapMixin {
	@Unique
	private static final boolean cadencia$reuse = !Boolean.getBoolean("cadencia.disableReuse");
	@Unique
	private @Nullable Iterable<FeatureRenderer<?>> cadencia$values;

	/** The original iterable still reads the live array. Only put can replace that array. */
	@WrapMethod(method = "values")
	private Iterable<FeatureRenderer<?>> cadencia$values(final Operation<Iterable<FeatureRenderer<?>>> original) {
		if (!cadencia$reuse) {
			return original.call();
		}

		if (this.cadencia$values == null) {
			this.cadencia$values = original.call();
		}

		return this.cadencia$values;
	}

	@Inject(method = "put", at = @At("HEAD"))
	private void cadencia$invalidate(final CallbackInfo ci) {
		this.cadencia$values = null;
	}
}
