package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.Stage;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
	@WrapMethod(method = "extractVisibleEntities")
	private void cadencia$extractVisibleEntities(final Camera camera, final Frustum frustum, final DeltaTracker delta, final LevelRenderState state, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(camera, frustum, delta, state);
			return;
		}

		long start = System.nanoTime();
		try {
			original.call(camera, frustum, delta, state);
		} finally {
			Frames.record(Stage.ENTITIES, start);
		}
	}

	@WrapMethod(method = "extractVisibleBlockEntities")
	private void cadencia$extractVisibleBlockEntities(final Camera camera, final float delta, final LevelRenderState state, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(camera, delta, state);
			return;
		}

		long start = System.nanoTime();
		try {
			original.call(camera, delta, state);
		} finally {
			Frames.record(Stage.BLOCK_ENTITIES, start);
		}
	}
}
