package dev.cadencia.item;

import java.util.List;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jspecify.annotations.Nullable;

/** Items of the same material go together, as Minecraft already does with creatures: changing it means closing a vertex builder and opening another. */
public final class ItemGroups {
	/** The game never changes it. The development scripts do. */
	static boolean enabled = !Boolean.getBoolean("cadencia.disableReuse");

	private ItemGroups() {
	}

	/** What those that can go together have in common, or null to leave this one as it comes. */
	public static @Nullable Object of(final List<BakedQuad> quads, final FoilType foil) {
		if (!enabled || quads.isEmpty()) {
			return null;
		}

		BakedQuad.MaterialInfo material = quads.getFirst().materialInfo();
		return switch (foil) {
			case NONE -> material.itemRenderType();
			case STANDARD -> material.itemGlintRenderType();
			case SPECIAL -> material.itemGlintSpecialRenderType();
		};
	}
}
