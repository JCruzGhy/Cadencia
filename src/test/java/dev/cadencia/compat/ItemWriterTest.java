package dev.cadencia.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev.cadencia.compat.sodium.ItemWriter;
import dev.cadencia.item.GeneratedItems;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** It has to leave in memory what Minecraft leaves. */
@Tag("compat")
class ItemWriterTest {
	private static final int LIGHT = 0x00A00070;
	private static final int OVERLAY = 0x000A0003;
	private static final int TINT = 0xFF336699;
	private static final int NORMAL = 32;

	@Test
	void writesWhatMinecraftWrites() throws ReflectiveOperationException {
		// More faces than fit at once.
		List<BakedQuad> quads = GeneratedItems.bake(GeneratedItems.texture(16, 8), 0, Sheets.cutoutItemSheet());
		assertTrue(quads.size() > 64);
		PoseStack poses = new PoseStack();
		poses.translate(3.0F, -1.0F, -7.0F);
		poses.last().rotate(new Quaternionf().rotateXYZ(0.3F, 1.1F, -0.4F));
		poses.scale(0.5F, 0.5F, 0.5F);
		ItemFeatureRenderer.Submit submit = submit(poses, quads);
		QuadInstance instance = new QuadInstance();
		instance.setLightCoords(LIGHT);
		instance.setOverlayCoords(OVERLAY);
		instance.setColor(TINT);
		byte[] expected = written(builder -> quads.forEach(quad -> builder.putBakedQuad(submit.pose(), quad, instance)));
		byte[] actual = written(builder -> assertTrue(ItemWriter.write(submit, quads, renderType -> builder)));
		assertEquals(expected.length, actual.length);
		int stride = DefaultVertexFormat.ENTITY.getVertexSize();
		for (int i = 0; i < expected.length; i++) {
			// Each rounds a normal in its own way.
			int margin = i % stride >= NORMAL ? 1 : 0;
			assertTrue(Math.abs(expected[i] - actual[i]) <= margin, "byte " + i % stride + " of vertex " + i / stride + ": " + expected[i] + " and " + actual[i]);
		}
	}

	@Test
	void leavesMirrorsAndMixedMaterialsAlone() throws ReflectiveOperationException {
		List<BakedQuad> quads = GeneratedItems.bake(GeneratedItems.texture(16, 1), 0, Sheets.cutoutItemSheet());
		PoseStack mirror = new PoseStack();
		mirror.scale(-1.0F, 1.0F, 1.0F);
		assertFalse(ItemWriter.write(submit(mirror, quads), quads, renderType -> {
			throw new AssertionError("nothing to write");
		}));
		List<BakedQuad> mixed = List.of(quads.getFirst(), GeneratedItems.bake(GeneratedItems.texture(16, 1), 0, Sheets.cutoutBlockItemSheet()).getFirst());
		assertFalse(ItemWriter.write(submit(new PoseStack(), mixed), mixed, renderType -> {
			throw new AssertionError("nothing to write");
		}));
	}

	private static ItemFeatureRenderer.Submit submit(final PoseStack poses, final List<BakedQuad> quads) {
		return new ItemFeatureRenderer.Submit(poses.last().copy(), ItemDisplayContext.GROUND, LIGHT, OVERLAY, 0, new int[]{TINT}, quads, FoilType.NONE);
	}

	private static byte[] written(final Consumer<BufferBuilder> writing) {
		try (ByteBufferBuilder memory = new ByteBufferBuilder(1 << 16)) {
			BufferBuilder builder = new BufferBuilder(memory, PrimitiveTopology.QUADS, DefaultVertexFormat.ENTITY);
			writing.accept(builder);
			try (var mesh = builder.buildOrThrow()) {
				ByteBuffer vertices = mesh.vertexBuffer();
				byte[] bytes = new byte[vertices.remaining()];
				vertices.get(bytes);
				return bytes;
			}
		}
	}
}
