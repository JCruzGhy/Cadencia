package dev.cadencia.item;

import com.mojang.math.Quadrant;
import dev.cadencia.item.Outline.Edge;
import dev.cadencia.item.Outline.Side;
import dev.cadencia.item.Outline.Strip;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * One texture of an item that Minecraft makes from it: a front, a back and a side for each piece of its edge. It is recognized by its
 * measures instead of taken from ItemModelGenerator, because Sodium makes the sides on its own.
 */
record FlatLayer(BakedQuad front, BakedQuad back, List<BakedQuad> sides) {
	private static final float UNITS = 16.0F;
	private static final float FRONT = 8.49F / UNITS;
	private static final float BACK = 7.51F / UNITS;
	private static final float NEAR = 1.0E-5F;
	/** What keeps each layer's sides out of those below, which would flicker. */
	private static final float LAYER_OFFSET = 0.005F;
	private static final float TEXEL_INSET = 0.01F;
	private static final ModelBaker.Interner AS_THEY_ARE = new ModelBaker.Interner() {
		@Override
		public Vector3fc vector(final Vector3fc vector) {
			return vector;
		}

		@Override
		public BakedQuad.MaterialInfo materialInfo(final BakedQuad.MaterialInfo material) {
			return material;
		}
	};

	/** The layers that make up a whole item, or none if any part of it is something else. */
	static List<FlatLayer> of(final List<BakedQuad> quads) {
		List<FlatLayer> layers = new ArrayList<>();
		int start = 0;
		while (start < quads.size()) {
			int end = start + 1;
			while (end < quads.size() && !isFront(quads.get(end))) {
				end++;
			}

			FlatLayer layer = read(quads.subList(start, end));
			if (layer == null) {
				return List.of();
			}

			layers.add(layer);
			start = end;
		}

		return layers;
	}

	private static @Nullable FlatLayer read(final List<BakedQuad> quads) {
		if (quads.size() < 2 || !isFront(quads.getFirst()) || !isPlate(quads.get(1), Direction.NORTH, BACK)) {
			return null;
		}

		BakedQuad front = quads.getFirst();
		for (BakedQuad quad : quads) {
			if (!quad.materialInfo().equals(front.materialInfo()) || !Facing.matches(quad)) {
				return null;
			}
		}

		List<BakedQuad> sides = quads.subList(2, quads.size());
		return sides.stream().allMatch(FlatLayer::isSide) ? new FlatLayer(front, quads.get(1), sides) : null;
	}

	private static boolean isFront(final BakedQuad quad) {
		return isPlate(quad, Direction.SOUTH, FRONT);
	}

	/** From corner to corner of the block, at that depth. */
	private static boolean isPlate(final BakedQuad quad, final Direction direction, final float depth) {
		if (quad.direction() != direction) {
			return false;
		}

		for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
			Vector3fc corner = quad.position(i);
			if (Math.abs(corner.z() - depth) > NEAR || !isEnd(corner.x()) || !isEnd(corner.y())) {
				return false;
			}
		}

		return true;
	}

	private static boolean isEnd(final float coordinate) {
		return Math.abs(coordinate) < NEAR || Math.abs(coordinate - 1.0F) < NEAR;
	}

	/** From a little behind the back to a little before the front. */
	private static boolean isSide(final BakedQuad quad) {
		if (quad.direction().getAxis() == Direction.Axis.Z) {
			return false;
		}

		for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
			float beyond = Math.abs(quad.position(i).z() - 0.5F) - (FRONT - 0.5F);
			if (beyond < 0.0F || beyond > 0.01F) {
				return false;
			}
		}

		return true;
	}

	private SpriteContents texture() {
		return this.front.materialInfo().sprite().contents();
	}

	/** As in {@link Outline#cellSize}. */
	int cellSize(final int divisions) {
		return Outline.cellSize(this.texture().width(), this.texture().height(), divisions);
	}

	/** One for each frame of its texture. */
	List<Outline> outlines() {
		SpriteContents texture = this.texture();
		int width = texture.width();
		int height = texture.height();
		return texture.getUniqueFrames().intStream().mapToObj(frame -> {
			BitSet opaque = new BitSet(width * height);
			for (int i = 0; i < width * height; i++) {
				opaque.set(i, !texture.isTransparent(frame, i % width, i / width));
			}

			return new Outline(opaque, width, height);
		}).toList();
	}

	void addTo(final List<BakedQuad> quads) {
		quads.add(this.front);
		quads.add(this.back);
		quads.addAll(this.sides);
	}

	/** The same front and back, with other sides. */
	void addWithSides(final List<BakedQuad> quads, final List<Side> simpler) {
		quads.add(this.front);
		quads.add(this.back);
		simpler.forEach(side -> quads.add(this.bake(side)));
	}

	private BakedQuad bake(final Side side) {
		SpriteContents texture = this.texture();
		float unitsX = UNITS / texture.width();
		float unitsY = UNITS / texture.height();
		float offset = Math.max(0, this.front.materialInfo().tintIndex()) * LAYER_OFFSET;
		float halfDepth = Math.abs(this.sides.getFirst().position0().z() - 0.5F) * UNITS;
		Vector3f from = new Vector3f(0.0F, 0.0F, UNITS / 2.0F - halfDepth);
		Vector3f to = new Vector3f(0.0F, 0.0F, UNITS / 2.0F + halfDepth);
		Strip colour = side.colour();
		float lineFrom = colour.line() + TEXEL_INSET;
		float lineTo = colour.line() + 1.0F - TEXEL_INSET;
		CuboidFace.UVs uvs;
		if (side.edge().isHorizontal()) {
			from.x = side.from() * unitsX;
			to.x = side.to() * unitsX;
			from.y = UNITS - side.line() * unitsY + (side.edge() == Edge.TOP ? offset : -offset);
			to.y = from.y;
			uvs = new CuboidFace.UVs(colour.from() * unitsX, lineFrom * unitsY, colour.to() * unitsX, lineTo * unitsY);
		} else {
			from.x = side.line() * unitsX + (side.edge() == Edge.RIGHT ? offset : -offset);
			to.x = from.x;
			from.y = UNITS - side.to() * unitsY;
			to.y = UNITS - side.from() * unitsY;
			uvs = new CuboidFace.UVs(lineFrom * unitsX, colour.from() * unitsY, lineTo * unitsX, colour.to() * unitsY);
		}

		return FaceBakery.bakeQuad(
			AS_THEY_ARE, from, to, uvs, Quadrant.R0, this.front.materialInfo(), directionOf(side.edge()), BlockModelRotation.IDENTITY, null
		);
	}

	private static Direction directionOf(final Edge edge) {
		return switch (edge) {
			case TOP -> Direction.UP;
			case BOTTOM -> Direction.DOWN;
			case LEFT -> Direction.WEST;
			case RIGHT -> Direction.EAST;
		};
	}
}
