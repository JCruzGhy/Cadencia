package dev.cadencia.mixin;

import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.client.renderer.state.level.QuadParticleRenderState$Storage")
public interface ParticleStorageAccess {
	@Accessor("floatValues")
	float[] cadencia$values();

	@Accessor("currentParticleIndex")
	int cadencia$count();

	@Invoker("forEachParticle")
	void cadencia$visit(final QuadParticleRenderState.ParticleConsumer consumer);
}
