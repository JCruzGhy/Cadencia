package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cadencia.render.SortPass;
import dev.cadencia.work.ClientWork;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SubmitNodeStorage.class)
public abstract class SubmitStorageMixin {
	@WrapMethod(method = "drainPhases")
	private void cadencia$drain(final Consumer<FeatureRenderPhase<?>> consumer, final Operation<Void> original) {
		if (!ClientWork.ITEMS) {
			original.call(consumer);
			return;
		}

		try (SortPass pass = new SortPass()) {
			pass.schedule((SubmitNodeStorage)(Object)this);
			original.call(consumer);
		}
	}
}
