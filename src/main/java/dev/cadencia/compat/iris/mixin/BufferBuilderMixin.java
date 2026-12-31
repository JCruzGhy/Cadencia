package dev.cadencia.compat.iris.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Iris completes a face when its four corners have been written one by one, and has a flag to leave out the last vertex when Sodium wrote it
 * together with others. It is raised in Sodium's method, but by a name that it no longer has. So an item written corner by corner after another that
 * went at once took a corner from it, and so did all that came later: their normals were wrong, and dark patches came out. Cadencia is
 * who mixes them. After the mixins of both, which add what is used here.
 */
@Mixin(value = BufferBuilder.class, priority = 1500)
public abstract class BufferBuilderMixin {
	@Dynamic("Of MixinBufferBuilder, in Iris")
	@Shadow(remap = false)
	private boolean skipEndVertexOnce;

	@Dynamic("Of BufferBuilderMixin, in Sodium")
	@Inject(method = "sodium$push", at = @At("TAIL"), remap = false)
	private void cadencia$leaveOutTheLastVertex(final CallbackInfo ci) {
		this.skipEndVertexOnce = true;
	}
}
