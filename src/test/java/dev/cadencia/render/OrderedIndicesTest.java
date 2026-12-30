package dev.cadencia.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import org.junit.jupiter.api.Test;

class OrderedIndicesTest {
	@Test
	void reusesOnlyTheSequenceForThatSize() {
		OrderedIndices cache = new OrderedIndices();
		int[] pair = cache.forDistances(FloatArrayList.of(8, 1));
		assertArrayEquals(new int[]{0, 1}, pair);
		assertSame(pair, cache.forDistances(FloatArrayList.of(2, 2)));
		assertNull(cache.forDistances(FloatArrayList.of(1, 2)));
		assertNull(cache.forDistances(new FloatArrayList(new float[257])));
		assertNull(cache.forDistances(FloatArrayList.of(-0.0F, 0.0F)));
	}

	@Test
	void realPhasePreservesTiesAndClearsEveryBatch() {
		Random random = new Random(26041L);
		TranslucentFeatureRenderPhase phase = new TranslucentFeatureRenderPhase();
		for (int size : new int[]{0, 1, 2, 32, 256, 257, 3, 32}) {
			List<Entry> expected = new ArrayList<>();
			for (int i = 0; i < size; i++) {
				expected.add(new Entry(i, random.nextInt(8)));
			}

			expected.forEach(phase::submit);
			expected.sort(Comparator.comparingDouble(Entry::distanceToCameraSq).reversed());
			for (int pass = 0; pass < 2; pass++) {
				if (pass > 0) {
					expected.forEach(phase::submit);
				}

				List<Entry> actual = new ArrayList<>();
				phase.sortInto((node, strict) -> {
					assertTrue(strict);
					actual.add((Entry)node);
				});
				assertEquals(expected, actual);
				assertTrue(phase.isEmpty());
			}
		}
	}

	@Test
	void changingRenderersInvalidatesTheBorrowedView() {
		FeatureRendererMap map = new FeatureRendererMap();
		var empty = map.values();
		assertSame(empty, map.values());
		ModelFeatureRenderer model = new ModelFeatureRenderer();
		map.put(ModelFeatureRenderer.TYPE, model);
		assertNotSame(empty, map.values());
		assertSame(model, map.values().iterator().next());
	}

	private record Entry(int index, float distanceToCameraSq) implements TranslucentSubmit {
		@Override
		public FeatureRendererType<Entry> featureType() {
			throw new AssertionError("Sorting does not need the feature type");
		}
	}
}
