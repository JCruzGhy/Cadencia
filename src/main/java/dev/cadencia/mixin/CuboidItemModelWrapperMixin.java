package dev.cadencia.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.cadencia.item.DetailedQuads;
import dev.cadencia.item.ItemView;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CuboidItemModelWrapper.class)
public abstract class CuboidItemModelWrapperMixin {
	@ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/resources/model/geometry/ItemQuads;split(Ljava/util/List;)Lnet/minecraft/client/resources/model/geometry/ItemQuads;"))
	private ItemQuads cadencia$withSimplerSides(final ItemQuads quads) {
		return ItemView.ENABLED ? DetailedQuads.withSimplerSides(quads) : quads;
	}
}
