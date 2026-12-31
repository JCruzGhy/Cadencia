package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cadencia.compat.ShadowPass;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.Stage;
import dev.cadencia.render.ExtractedCreatures;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin implements ExtractedCreatures.Holder {
	@Unique
	private final ExtractedCreatures cadencia$creatures = new ExtractedCreatures();

	@Override
	public ExtractedCreatures cadencia$creatures() {
		return this.cadencia$creatures;
	}

	@ModifyReturnValue(method = "extractEntity", at = @At("RETURN"))
	private EntityRenderState cadencia$keepForItsShadow(final EntityRenderState state, final @Local(argsOnly = true) Entity creature) {
		if (ShadowPass.areDrawn()) {
			this.cadencia$creatures.add(creature, state);
		}

		return state;
	}

	@WrapMethod(method = "extractVisibleEntities")
	private void cadencia$extractVisibleEntities(final Camera camera, final Frustum frustum, final DeltaTracker delta, final LevelRenderState state, final Operation<Void> original) {
		this.cadencia$creatures.clear();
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
