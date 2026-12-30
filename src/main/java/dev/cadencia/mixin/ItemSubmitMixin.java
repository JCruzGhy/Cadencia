package dev.cadencia.mixin;

import dev.cadencia.item.ItemGroups;
import java.util.List;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.submit.BatchableSubmit;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Only the phases that may change the order look at this. What is translucent keeps its own. */
@Mixin(ItemFeatureRenderer.Submit.class)
public abstract class ItemSubmitMixin implements BatchableSubmit {
	@Shadow
	@Final
	private List<BakedQuad> quads;
	@Shadow
	@Final
	private FoilType foilType;

	@Override
	public @Nullable Object batchKey() {
		return ItemGroups.of(this.quads, this.foilType);
	}
}
