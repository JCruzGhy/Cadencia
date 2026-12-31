package dev.cadencia.compat.iris;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.irisshaders.iris.vertices.ImmediateState;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.lwjgl.system.MemoryStack;

/** Iris adds to each face what shaders need of it, from its four corners. */
@Tag("compat")
class FacesAfterSodiumTest {
	private static final VertexFormat FORMAT = IrisVertexFormats.ENTITY;

	@BeforeEach
	void inAWorld() {
		ImmediateState.isRenderingLevel = true;
	}

	@AfterEach
	void outOfIt() {
		ImmediateState.isRenderingLevel = false;
	}

	@Test
	void aFaceIsTheSameAloneAndAfterOthersWrittenAtOnce() {
		byte[] alone = written(FacesAfterSodiumTest::face);
		byte[] after = written(builder -> {
			this.othersAtOnce(builder);
			face(builder);
		});
		assertArrayEquals(alone, Arrays.copyOfRange(after, after.length - alone.length, after.length));
	}

	private void othersAtOnce(final BufferBuilder builder) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			int vertices = 8;
			VertexBufferWriter.sodium$of(builder).sodium$push(stack, stack.ncalloc(4, vertices, FORMAT.getVertexSize()), vertices, FORMAT);
		}
	}

	private static void face(final BufferBuilder builder) {
		for (int i = 0; i < 4; i++) {
			float x = i == 1 || i == 2 ? 1.0F : 0.0F;
			float y = i > 1 ? 1.0F : 0.0F;
			builder.addVertex(x, y, 3.0F).setColor(-1).setUv(x, y).setOverlay(0).setLight(0).setNormal(0.0F, 1.0F, 0.0F);
		}
	}

	private static byte[] written(final Consumer<BufferBuilder> writing) {
		try (ByteBufferBuilder memory = new ByteBufferBuilder(1 << 12)) {
			BufferBuilder builder = new BufferBuilder(memory, PrimitiveTopology.QUADS, FORMAT);
			asWithAShaderPack(builder);
			writing.accept(builder);
			try (var mesh = builder.buildOrThrow()) {
				ByteBuffer vertices = mesh.vertexBuffer();
				byte[] bytes = new byte[vertices.remaining()];
				vertices.get(bytes);
				return bytes;
			}
		}
	}

	/** Iris does this when the builder is made, if there is a pack in use. */
	private static void asWithAShaderPack(final BufferBuilder builder) {
		set(builder, "extending", true);
		Map.of("positionOffset", "Position", "uvOffset", "UV0", "normalOffset", "Normal", "midTexOffset", "mc_midTexCoord", "tangentOffset", "at_tangent")
			.forEach((field, element) -> set(builder, field, IrisVertexFormats.getOffset(FORMAT, element)));
	}

	private static void set(final BufferBuilder builder, final String name, final Object value) {
		try {
			Field field = BufferBuilder.class.getDeclaredField(name);
			field.setAccessible(true);
			field.set(builder, value);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("Iris no longer has " + name, e);
		}
	}
}
