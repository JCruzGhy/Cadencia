package dev.cadencia.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("mixins")
class ItemGroupsTest {
	@Test
	void itemsOfAMaterialGoTogetherInTheOrderTheyCame() throws ReflectiveOperationException {
		RenderType items = Sheets.cutoutItemSheet();
		RenderType blocks = Sheets.cutoutBlockItemSheet();
		SimpleFeatureRenderPhase phase = new SimpleFeatureRenderPhase();
		for (int i = 0; i < 12; i++) {
			phase.submit(item(i % 3 == 0 ? blocks : items, i));
		}

		List<List<Integer>> groups = new ArrayList<>();
		phase.sortInto(new FeatureRenderPhase.Output() {
			@Override
			public void accept(final SubmitNode submit, final boolean strictlyOrdered) {
				throw new AssertionError("items come in groups");
			}

			@Override
			public <Submit extends SubmitNode> void acceptFeatureGroup(final FeatureRendererType<Submit> type, final Collection<Submit> submits, final boolean strictlyOrdered) {
				if (!submits.isEmpty()) {
					groups.add(submits.stream().map(submit -> ((ItemFeatureRenderer.Submit)(Object)submit).lightCoords()).toList());
				}
			}
		});
		groups.sort((one, other) -> one.getFirst() - other.getFirst());
		assertEquals(List.of(List.of(0, 3, 6, 9), List.of(1, 2, 4, 5, 7, 8, 10, 11)), groups);
	}

	private static ItemFeatureRenderer.Submit item(final RenderType renderType, final int number) throws ReflectiveOperationException {
		return new ItemFeatureRenderer.Submit(
			new PoseStack().last(), ItemDisplayContext.GROUND, number, 0, 0, new int[0],
			GeneratedItems.bake(GeneratedItems.texture(16, 1), 0, renderType), FoilType.NONE
		);
	}
}
