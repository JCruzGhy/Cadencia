package dev.cadencia.compat.iris.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cadencia.render.ExtractedCreatures;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Iris extracts the creatures again to draw their shadows, at the same moment of the same frame as for the picture. */
@Mixin(value = ShadowRenderer.class, remap = false)
public abstract class ShadowRendererMixin {
	@WrapOperation(method = "extractVisibleEntities", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
	private EntityRenderState cadencia$asInThePicture(final EntityRenderDispatcher dispatcher, final Entity creature, final float partialTick,
		final Operation<EntityRenderState> original) {
		EntityRenderState state = cadencia$creatures().get(creature);
		return state == null ? original.call(dispatcher, creature, partialTick) : state;
	}

	@Inject(method = "extractVisibleEntities", at = @At("TAIL"))
	private void cadencia$taken(final CallbackInfo ci) {
		cadencia$creatures().clear();
	}

	/** Of the player whose view is being drawn. */
	@Unique
	private static ExtractedCreatures cadencia$creatures() {
		return ((ExtractedCreatures.Holder)Minecraft.getInstance().levelExtractor).cadencia$creatures();
	}
}
