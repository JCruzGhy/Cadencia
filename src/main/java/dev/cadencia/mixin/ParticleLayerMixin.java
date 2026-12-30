package dev.cadencia.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cadencia.render.ParticleCorners;
import dev.cadencia.work.ClientWork;
import java.util.Map;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuadParticleRenderState.class)
public abstract class ParticleLayerMixin {
	@Shadow
	@Final
	private Map<SingleQuadParticle.Layer, ?> particles;

	@Shadow
	protected abstract void renderRotatedQuad(final VertexConsumer builder, final float x, final float y, final float z,
		final float qx, final float qy, final float qz, final float qw, final float scale,
		final float u0, final float u1, final float v0, final float v1, final int color, final int light);

	@Inject(method = "buildLayer", at = @At("HEAD"), cancellable = true)
	private void cadencia$layer(final SingleQuadParticle.Layer layer, final VertexConsumer builder, final CallbackInfo ci) {
		if (!ClientWork.PARTICLES || !QuadParticleRenderState.class.equals(this.getClass())
			|| !(this.particles.get(layer) instanceof ParticleStorageAccess storage)) {
			return;
		}

		try (ParticleCorners batch = ParticleCorners.start(ClientWork.POOL, storage.cadencia$values(), storage.cadencia$count())) {
			if (batch == null) {
				return;
			}

			storage.cadencia$visit((x, y, z, qx, qy, qz, qw, scale, u0, u1, v0, v1, color, light) -> {
				if (!batch.emit(builder, x, y, z, qx, qy, qz, qw, scale, u0, u1, v0, v1, color, light)) {
					this.renderRotatedQuad(builder, x, y, z, qx, qy, qz, qw, scale, u0, u1, v0, v1, color, light);
				}
			});
			ci.cancel();
		}
	}
}
