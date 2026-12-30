package dev.cadencia.render;

import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;

/** Borrowed only by the loop in sortInto. No geometry, material or camera survives the call. */
public final class OrderedIndices {
	private static final int LIMIT = 256;
	private final int[][] sequences = new int[LIMIT + 1][];

	public OrderedIndices() {
		for (int size = 0; size <= LIMIT; size++) {
			int[] indices = new int[size];
			Arrays.setAll(indices, i -> i);
			this.sequences[size] = indices;
		}
	}

	public @Nullable int[] forDistances(final FloatList distances) {
		int size = distances.size();
		if (size > LIMIT) {
			return null;
		}

		for (int i = 1; i < size; i++) {
			if (Float.compare(distances.getFloat(i - 1), distances.getFloat(i)) < 0) {
				return null;
			}
		}

		return this.sequences[size];
	}
}
