package dev.cadencia.item;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.RandomAccess;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.jspecify.annotations.Nullable;

/**
 * The faces of an item, which for the rest of the game are a list like any other, and with them the same item with simpler sides. They
 * go together so that they are forgotten together when resources reload.
 */
public final class DetailedQuads extends AbstractList<BakedQuad> implements RandomAccess {
	/** Cells along the texture, from the simplest. */
	private static final int[] DIVISIONS = {16, 32, 64};

	private final List<BakedQuad> full;
	private final List<Level> simpler;

	private DetailedQuads(final List<BakedQuad> full, final List<Level> simpler) {
		this.full = full;
		this.simpler = simpler;
	}

	/** Its faces are made when someone sees them: few of all the items ever are. */
	private static final class Level {
		private final int divisions;
		private final List<TracedLayer> layers;
		private @Nullable List<BakedQuad> quads;

		Level(final int divisions, final List<TracedLayer> layers) {
			this.divisions = divisions;
			this.layers = layers;
		}

		List<BakedQuad> quads() {
			if (this.quads == null) {
				List<BakedQuad> baked = new ArrayList<>();
				this.layers.forEach(layer -> layer.addTo(baked, this.divisions));
				this.quads = List.copyOf(baked);
			}

			return this.quads;
		}
	}

	/** With the outlines read while the game still has the texture in memory. */
	private record TracedLayer(FlatLayer layer, List<Outline> outlines) {
		/** One with few texels keeps its own sides. */
		void addTo(final List<BakedQuad> quads, final int divisions) {
			int cell = this.layer.cellSize(divisions);
			if (cell > 0) {
				this.layer.addWithSides(quads, Outline.sides(this.outlines, cell));
			} else {
				this.layer.addTo(quads);
			}
		}
	}

	public static ItemQuads withSimplerSides(final ItemQuads quads) {
		List<BakedQuad> solid = of(quads.solid());
		List<BakedQuad> translucent = of(quads.translucent());
		return solid == quads.solid() && translucent == quads.translucent() ? quads : new ItemQuads(quads.all(), solid, translucent);
	}

	/** The same list if any part of it is not a flat item. */
	static List<BakedQuad> of(final List<BakedQuad> quads) {
		List<FlatLayer> layers = FlatLayer.of(quads);
		if (layers.isEmpty()) {
			return quads;
		}

		List<TracedLayer> traced = layers.stream().map(layer -> new TracedLayer(layer, layer.outlines())).toList();
		List<Level> levels = new ArrayList<>();
		for (int divisions : DIVISIONS) {
			if (layers.stream().anyMatch(layer -> layer.cellSize(divisions) > 0)) {
				levels.add(new Level(divisions, traced));
			}
		}

		return new DetailedQuads(quads, List.copyOf(levels));
	}

	/** The simplest whose steps are not longer than that, where 1 is the width of the item. */
	List<BakedQuad> withStepsUpTo(final float longest) {
		for (Level level : this.simpler) {
			if (1.0F / level.divisions <= longest) {
				return level.quads();
			}
		}

		return this.full;
	}

	@Override
	public BakedQuad get(final int index) {
		return this.full.get(index);
	}

	@Override
	public int size() {
		return this.full.size();
	}
}
