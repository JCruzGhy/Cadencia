package dev.cadencia.mixin;

import dev.cadencia.profile.BuilderCounts;
import dev.cadencia.profile.Frames;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderTypeFeatureRenderer.class)
public abstract class RenderTypeFeatureRendererMixin {
	@Inject(method = "prepareGroup", at = @At("HEAD"))
	private void cadencia$enter(final CallbackInfo ci) {
		if (Frames.ENABLED) {
			BuilderCounts.enter(this.getClass().getSimpleName());
		}
	}
}
