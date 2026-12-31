package dev.cadencia.compat.reanimal;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.world.item.ItemDisplayContext;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("compat")
class GlowLightTest {
	/** It would say yes if the mod no longer had what this asks. */
	@Test
	void itemsFarFromAnyLightOfTheModAreLeftToCadencia() {
		ItemFeatureRenderer.Submit submit = new ItemFeatureRenderer.Submit(
			new PoseStack().last(), ItemDisplayContext.GROUND, 0, 0, 0, new int[0], List.of(), FoilType.NONE
		);
		assertFalse(GlowLight.mayReach(submit));
	}
}
