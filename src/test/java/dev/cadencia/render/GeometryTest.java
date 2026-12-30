package dev.cadencia.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cadencia.work.Workers;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class GeometryTest {
	@Test
	void transparentOrderPreservesTiesAndFloatComparison() {
		float[] distances = {0, 3, 3, -0.0F, Float.NaN, Float.POSITIVE_INFINITY, -2};
		assertArrayEquals(new int[]{4, 5, 1, 2, 0, 3, 6}, SortPass.order(distances));
	}

	@Test
	void nestedPassesCannotTakeEachOthersResultsOrUseChangedDistances() throws InterruptedException {
		FloatArrayList values = FloatArrayList.wrap(new float[300]);
		SortPass.Source source = () -> values;
		try (Workers pool = new Workers(1); SortPass outer = new SortPass()) {
			outer.offer(source, pool);
			barrier(pool);
			try (SortPass inner = new SortPass()) {
				assertNull(SortPass.take(source));
				inner.offer(source, pool);
				barrier(pool);
				values.set(2, 10.0F);
				assertNull(SortPass.take(source));
			}

			values.set(2, 0.0F);
			assertArrayEquals(SortPass.order(values.toFloatArray()), SortPass.take(source));
			assertNull(SortPass.take(source));
		}

		assertNull(SortPass.take(source));
	}

	@Test
	void declinedLayersLeaveTheOriginalVisitorInControl() {
		try (Workers pool = new Workers(0)) {
			assertNull(ParticleCorners.start(pool, new float[256 * 12], 256));
		}

		try (Workers pool = new Workers(1)) {
			assertNull(ParticleCorners.start(pool, new float[255 * 12], 255));
			assertNull(ParticleCorners.start(pool, new float[100], 256));
		}
	}

	@Test
	void emittedCornersMatchTheGameIncludingOrderColorLightAndUv() throws InterruptedException {
		float[] input = new float[257 * 12];
		float[] particle = {12, 4, -5, 0.3F, -0.4F, 0.1F, 0.85F, 0.67F, 0.2F, 0.7F, 0.15F, 0.95F};
		for (int offset = 0; offset < input.length; offset += 12) {
			System.arraycopy(particle, 0, input, offset, 12);
		}

		List<Object> actual = new ArrayList<>();
		List<Object> expected = new ArrayList<>();
		VertexConsumer builder = capture(actual);
		try (Workers pool = new Workers(1); ParticleCorners batch = ParticleCorners.start(pool, input, 257)) {
			assertNotNull(batch);
			Arrays.fill(input, 0);
			barrier(pool);
			for (int i = 0; i < 128; i++) {
				assertFalse(emit(batch, builder, 12));
			}

			assertFalse(emit(batch, builder, 20));
			assertTrue(actual.isEmpty());
			assertTrue(emit(batch, builder, 12));
			new Reference().draw(capture(expected));
			assertEquals(expected, actual);
		}
	}

	private static boolean emit(final ParticleCorners batch, final VertexConsumer builder, final float x) {
		return batch.emit(builder, x, 4, -5, 0.3F, -0.4F, 0.1F, 0.85F, 0.67F, 0.2F, 0.7F, 0.15F, 0.95F, 0x8899AABB, 0x3030);
	}

	private static final class Reference extends QuadParticleRenderState {
		void draw(final VertexConsumer builder) {
			this.renderRotatedQuad(builder, 12, 4, -5, 0.3F, -0.4F, 0.1F, 0.85F, 0.67F, 0.2F, 0.7F, 0.15F, 0.95F, 0x8899AABB, 0x3030);
		}
	}

	static VertexConsumer capture(final List<Object> sink) {
		return (VertexConsumer)Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(), new Class<?>[]{VertexConsumer.class},
			(proxy, method, args) -> {
				sink.add(method.getName());
				sink.addAll(Arrays.asList(args));
				return method.getReturnType() == void.class ? null : proxy;
			});
	}

	static void barrier(final Workers pool) throws InterruptedException {
		CountDownLatch reached = new CountDownLatch(1);
		try (var job = pool.tryStart(reached, latch -> {
			latch.countDown();
			return true;
		})) {
			assertNotNull(job);
			assertTrue(reached.await(3, TimeUnit.SECONDS));
		}
	}
}
