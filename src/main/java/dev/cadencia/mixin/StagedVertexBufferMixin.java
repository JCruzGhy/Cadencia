package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.cadencia.profile.BuilderCounts;
import dev.cadencia.profile.Frames;
import net.minecraft.client.renderer.StagedVertexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StagedVertexBuffer.class)
public abstract class StagedVertexBufferMixin {
	@ModifyExpressionValue(method = "getVertexBuilder", at = @At(value = "NEW", target = "com/mojang/blaze3d/vertex/BufferBuilder"))
	private BufferBuilder cadencia$opened(final BufferBuilder builder) {
		if (Frames.ENABLED) {
			BuilderCounts.opened();
		}

		return builder;
	}

	@ModifyExpressionValue(
		method = "appendDraw(Lcom/mojang/blaze3d/vertex/VertexFormat;Lcom/mojang/renderpearl/api/pipeline/PrimitiveTopology;Lcom/mojang/blaze3d/vertex/VertexSorting;)Lnet/minecraft/client/renderer/StagedVertexBuffer$Draw;",
		at = @At(value = "NEW", target = "net/minecraft/client/renderer/StagedVertexBuffer$Draw"))
	private StagedVertexBuffer.Draw cadencia$draw(final StagedVertexBuffer.Draw draw) {
		if (Frames.ENABLED) {
			BuilderCounts.draw();
		}

		return draw;
	}
}
