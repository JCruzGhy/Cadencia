package dev.cadencia.compat.sodium;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryStack;

/**
 * Writes the faces of an item together, through Sodium's public API. With a shader pack Sodium doesn't recognize the vertices of items and
 * they go one value at a time, but Iris does give it a way to write those of creatures at once, which are the same. Never load this class
 * without Sodium: ask {@link dev.cadencia.compat.FastItems} instead.
 */
public final class ItemWriter {
	private static final int MAX_QUADS = 64;
	private static final int QUAD_BYTES = BakedQuad.VERTEX_COUNT * EntityVertex.STRIDE;

	private final ItemFeatureRenderer.Submit submit;
	private final Vector3f scratch = new Vector3f();
	private @Nullable TextureAtlasSprite sprite;
	private @Nullable Direction direction;
	private int normal;

	private ItemWriter(final ItemFeatureRenderer.Submit submit) {
		this.submit = submit;
	}

	/** @return whether they are written. If not, nothing is */
	public static boolean write(final ItemFeatureRenderer.Submit submit, final List<BakedQuad> quads, final Function<RenderType, VertexConsumer> builders) {
		// In a mirror, Iris turns the normals of items around and leaves those of creatures.
		if (quads.isEmpty() || submit.pose().pose().determinant3x3() <= 0.0F) {
			return false;
		}

		RenderType renderType = renderTypeOf(submit, quads.getFirst());
		for (int i = 1; i < quads.size(); i++) {
			if (renderTypeOf(submit, quads.get(i)) != renderType) {
				return false;
			}
		}

		VertexBufferWriter writer = VertexBufferWriter.sodium$tryOf(builders.apply(renderType));
		if (writer == null) {
			return false;
		}

		new ItemWriter(submit).writeAll(quads, writer);
		return true;
	}

	private static RenderType renderTypeOf(final ItemFeatureRenderer.Submit submit, final BakedQuad quad) {
		BakedQuad.MaterialInfo material = quad.materialInfo();
		return submit.foilType() == FoilType.NONE ? material.itemRenderType() : material.itemGlintRenderType();
	}

	private void writeAll(final List<BakedQuad> quads, final VertexBufferWriter writer) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			long start = stack.nmalloc(Math.min(quads.size(), MAX_QUADS) * QUAD_BYTES);
			for (int from = 0; from < quads.size(); from += MAX_QUADS) {
				int count = Math.min(quads.size() - from, MAX_QUADS);
				for (int i = 0; i < count; i++) {
					this.put(start + (long)i * QUAD_BYTES, quads.get(from + i));
				}

				writer.sodium$push(stack, start, count * BakedQuad.VERTEX_COUNT, EntityVertex.FORMAT);
			}
		}
	}

	private void put(final long start, final BakedQuad quad) {
		BakedQuad.MaterialInfo material = quad.materialInfo();
		if (material.sprite() != this.sprite) {
			this.sprite = material.sprite();
			// Sodium only moves the animated textures that are in sight.
			SpriteUtil.INSTANCE.markSpriteActive(this.sprite);
		}

		PoseStack.Pose pose = this.submit.pose();
		if (quad.direction() != this.direction) {
			this.direction = quad.direction();
			Vector3f turned = pose.transformNormal(this.direction.getUnitVec3f(), this.scratch);
			this.normal = NormI8.pack(turned.x, turned.y, turned.z);
		}

		int colour = ARGB.toABGR(this.tintOf(material));
		int light = LightCoordsUtil.lightCoordsWithEmission(this.submit.lightCoords(), material.lightEmission());
		for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
			Vector3fc corner = quad.position(i);
			Vector3f place = pose.pose().transformPosition(corner, this.scratch);
			long uv = quad.packedUV(i);
			EntityVertex.write(
				start + (long)i * EntityVertex.STRIDE, place.x, place.y, place.z, colour,
				UVPair.unpackU(uv), UVPair.unpackV(uv),
				this.submit.overlayCoords(), light, this.normal
			);
		}
	}

	private int tintOf(final BakedQuad.MaterialInfo material) {
		int[] layers = this.submit.tintLayers();
		return material.isTinted() && material.tintIndex() < layers.length ? layers[material.tintIndex()] : -1;
	}
}
