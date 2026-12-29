package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.Stage;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FeatureRenderDispatcher.class)
public abstract class FeatureRenderDispatcherMixin {
	@WrapMethod(method = "prepareFrame")
	private FeatureRenderDispatcher.PreparedFrame cadencia$prepareFrame(final SubmitNodeStorage storage, final Operation<FeatureRenderDispatcher.PreparedFrame> original) {
		if (!Frames.ENABLED) {
			return original.call(storage);
		}

		long start = System.nanoTime();
		try {
			return original.call(storage);
		} finally {
			Frames.record(Stage.PREPARE, start);
		}
	}
}
