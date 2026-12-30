package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.device.GpuSurface;
import dev.cadencia.profile.Frames;
import dev.cadencia.profile.Stage;
import dev.cadencia.work.ClientWork;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "close", at = @At("HEAD"))
	private void cadencia$shutdown(final CallbackInfo ci) {
		if (Frames.ENABLED) {
			Frames.shutdown();
		}

		ClientWork.POOL.close();
	}

	@WrapMethod(method = "renderFrame")
	private void cadencia$renderFrame(final boolean advance, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(advance);
			return;
		}

		Frames.begin();
		try {
			original.call(advance);
		} finally {
			Frames.end();
		}
	}

	@WrapMethod(method = "tick")
	private void cadencia$tick(final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call();
			return;
		}

		long start = System.nanoTime();
		try {
			original.call();
		} finally {
			Frames.record(Stage.TICK, start);
		}
	}

	@WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;present()V"))
	private void cadencia$present(final GpuSurface surface, final Operation<Void> original) {
		if (!Frames.ENABLED) {
			original.call(surface);
			return;
		}

		long start = System.nanoTime();
		try {
			original.call(surface);
		} finally {
			Frames.record(Stage.PRESENT, start);
		}
	}
}
