package dev.cadencia.profile;

import com.mojang.logging.LogUtils;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Render thread only. A window ends before the set of views changes. */
public final class Frames {
	public static final boolean ENABLED = Boolean.getBoolean("cadencia.profile");
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ThreadMXBean CPU = ManagementFactory.getThreadMXBean();
	private static final Stage[] STAGES = Stage.values();
	private static final int CAPACITY = 4096;
	private static final long[] INTERVALS = new long[CAPACITY];
	private static final Object[] VIEWS = new Object[4];
	private static final long[][] TOTALS = new long[5][STAGES.length];
	private static final long[][] CURRENT = new long[5][STAGES.length];
	private static long previous;
	private static long cpuStart;
	private static long elapsed;
	private static long cpu;
	private static int count;
	private static int views;
	private static long orderedBatches;
	private static long orderedIndices;

	private static int active;
	private static boolean inFrame;
	private static int depth;

	private Frames() {
	}

	public static void reused(final int size) {
		orderedBatches++;
		orderedIndices += size;
	}

	public static void begin() {
		if (depth++ > 0) {
			return;
		}

		inFrame = true;
		active = 0;
		long now = System.nanoTime();
		long delta = now - previous;
		if (previous != 0 && delta > 0) {
			INTERVALS[count++] = delta;
			elapsed += delta;
			long used = cpuTime();
			if (used >= cpuStart && cpuStart >= 0) {
				cpu += used - cpuStart;
			}

			for (int i = 0; i <= views; i++) {
				for (int j = 0; j < CURRENT[i].length; j++) {
					TOTALS[i][j] += CURRENT[i][j];
					CURRENT[i][j] = 0;
				}
			}

			if (elapsed >= 5_000_000_000L || count == CAPACITY) {
				report();
				resetTotals();
			}
		}

		previous = now;
		cpuStart = cpuTime();
	}

	private static long cpuTime() {
		return CPU.isCurrentThreadCpuTimeSupported() && CPU.isThreadCpuTimeEnabled() ? CPU.getCurrentThreadCpuTime() : -1;
	}

	public static void end() {
		if (--depth == 0) {
			inFrame = false;
			active = 0;
		}
	}

	public static int enter(final Object renderer) {
		int saved = active;
		if (inFrame) {
			active = slot(renderer);
		}

		return saved;
	}

	private static int slot(final Object renderer) {
		for (int i = 0; i < views; i++) {
			if (VIEWS[i] == renderer) {
				return i + 1;
			}
		}

		if (views == VIEWS.length) {
			return 0;
		}

		resetTotals();
		VIEWS[views++] = renderer;
		return views;
	}

	public static void leave(final int saved) {
		active = saved;
	}

	public static void forget(final @Nullable Object renderer) {
		for (int i = 0; i < views; i++) {
			if (VIEWS[i] == renderer) {
				Arrays.fill(VIEWS, null);
				views = 0;
				active = 0;
				previous = 0;
				for (long[] values : CURRENT) {
					Arrays.fill(values, 0);
				}

				resetTotals();
				return;
			}
		}
	}

	public static void record(final Stage stage, final long start) {
		CURRENT[active][stage.ordinal()] += System.nanoTime() - start;
	}

	private static void resetTotals() {
		count = 0;
		orderedBatches = 0;
		orderedIndices = 0;
		elapsed = 0;
		cpu = 0;
		for (long[] values : TOTALS) {
			Arrays.fill(values, 0);
		}
	}

	private static void report() {
		Arrays.sort(INTERVALS, 0, count);
		LOGGER.info("[Cadencia] REUSE batches={} indices={}", orderedBatches, orderedIndices);
		LOGGER.info("[Cadencia] FRAME n={} views={} fps={} p50us={} p95us={} p99us={} maxUs={} cpuUs={}",
			count, views, Math.round(1e9 * count / elapsed), percentile(INTERVALS, count, 50) / 1000,
			percentile(INTERVALS, count, 95) / 1000, percentile(INTERVALS, count, 99) / 1000,
			INTERVALS[count - 1] / 1000, cpuStart < 0 ? -1 : cpu / count / 1000);
		for (int i = 0; i <= views; i++) {
			StringBuilder line = new StringBuilder();
			for (Stage stage : STAGES) {
				line.append(' ').append(stage).append('=').append(TOTALS[i][stage.ordinal()] / count / 1000);
			}

			LOGGER.info("[Cadencia] STAGES view={} avgUs{}", i, line);
		}
	}

	static long percentile(final long[] sorted, final int size, final int percent) {
		return sorted[(size * percent + 99) / 100 - 1];
	}
}
