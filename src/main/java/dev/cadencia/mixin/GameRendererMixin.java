package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.Stage;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@WrapMethod(method = "extract")
	private void cadencia$extract(final DeltaTracker delta, final boolean advance, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(delta, advance);
			return;
		}

		int previous = Frames.enter(this);
		long start = System.nanoTime();
		try {
			original.call(delta, advance);
		} finally {
			Frames.record(Stage.EXTRACT, start);
			Frames.leave(previous);
		}
	}

	@WrapMethod(method = "render")
	private void cadencia$render(final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call();
			return;
		}

		int previous = Frames.enter(this);
		long start = System.nanoTime();
		try {
			original.call();
		} finally {
			Frames.record(Stage.RENDER, start);
			Frames.leave(previous);
		}
	}

	@Inject(method = {"close", "setLevel", "onResourceManagerReload"}, at = @At("HEAD"))
	private void cadencia$invalidate(final CallbackInfo ci) {
		if (Frames.ENABLED) {
			Frames.forget(this);
		}
	}
}
