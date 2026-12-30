package dev.cadencia.profile;

import dev.cadencia.work.Batch;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;

/** Render thread only. A window ends before the set of views changes. */
public final class Frames {
	public static final boolean ENABLED = Boolean.getBoolean("cadencia.profile");
	private static final ThreadMXBean CPU = ManagementFactory.getThreadMXBean();
	private static final Stage[] STAGES = Stage.values();
	private static final int CAPACITY = 4096;
	private static final long[][] INTERVALS = new long[5][CAPACITY];
	private static final Object[] VIEWS = new Object[4];
	private static final long[][] TOTALS = new long[5][STAGES.length];
	private static final long[][] CURRENT = new long[5][STAGES.length];
	private static long generation;
	private static long frame;
	private static @Nullable Window window;
	private static long previous;
	private static long cpuStart;
	private static long elapsed;
	private static long cpu;
	private static int count;
	private static int views;
	private static long orderedBatches;
	private static long orderedIndices;
	private static final long[] SLOWEST = new long[STAGES.length];
	private static long slowest;
	private static long slowestEnd;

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
		frame++;
		active = 0;
		long now = System.nanoTime();
		long delta = now - previous;
		if (previous != 0 && delta > 0) {
			INTERVALS[0][count] = delta;
			elapsed += delta;
			long used = cpuTime();
			if (used >= cpuStart && cpuStart >= 0) {
				cpu += used - cpuStart;
			}

			boolean slow = delta > slowest;
			if (slow) {
				slowest = delta;
				slowestEnd = now;
				Arrays.fill(SLOWEST, 0);
			}

			for (int i = 0; i <= views; i++) {
				if (i > 0) {
					INTERVALS[i][count] = CURRENT[i][Stage.EXTRACT.ordinal()] + CURRENT[i][Stage.RENDER.ordinal()];
				}

				for (int j = 0; j < CURRENT[i].length; j++) {
					TOTALS[i][j] += CURRENT[i][j];
					if (slow) {
						SLOWEST[j] += CURRENT[i][j];
					}

					CURRENT[i][j] = 0;
				}
			}

			count++;
			if (elapsed >= 5_000_000_000L || count == CAPACITY) {
				window = new Window(count, elapsed, cpuStart < 0 ? -1 : cpu, orderedBatches, orderedIndices, SLOWEST.clone(), slowestEnd);
				Reports.start(scope(), views, count, INTERVALS, TOTALS);
				resetTotals(true);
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
			if (window != null) {
				Reports.finish(scope(), views, window);
				window = null;
			}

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

		invalidate();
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

				invalidate();
				return;
			}
		}
	}

	public static void record(final Stage stage, final long start) {
		CURRENT[active][stage.ordinal()] += System.nanoTime() - start;
	}

	private static void resetTotals(final boolean report) {
		ItemCounts.reset(report ? count : 0);
		BuilderCounts.reset(report ? count : 0);
		count = 0;
		orderedBatches = 0;
		orderedIndices = 0;
		elapsed = 0;
		cpu = 0;
		slowest = 0;
		for (long[] values : TOTALS) {
			Arrays.fill(values, 0);
		}
	}

	private static void invalidate() {
		generation++;
		if (window != null) {
			Reports.cancel();
			window = null;
		}

		resetTotals(false);
	}

	public static void shutdown() {
		Reports.shutdown();
	}

	private static Batch.Scope scope() {
		return new Batch.Scope(generation, frame, "profile");
	}

	/** The stages of the slowest frame are those of all its views together. */
	record Window(int count, long elapsed, long cpu, long batches, long indices, long[] slowest, long slowestEnd) {
	}

	static long percentile(final long[] sorted, final int size, final int percent) {
		return sorted[(size * percent + 99) / 100 - 1];
	}

	/** Out of a thousand, how many took longer than a screen of these hertz waits for. */
	static long late(final long[] sorted, final int hertz) {
		long budget = 1_000_000_000L / hertz;
		return Arrays.stream(sorted).filter(interval -> interval > budget).count() * 1000 / sorted.length;
	}
}
