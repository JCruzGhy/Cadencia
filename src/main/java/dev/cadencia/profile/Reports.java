package dev.cadencia.profile;

import com.mojang.logging.LogUtils;
import dev.cadencia.work.Batch;
import dev.cadencia.work.Workers;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Overlap sorting the last window with the next frame. Never send a renderer or a live buffer to a worker. */
final class Reports {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int THREADS = Math.clamp(Integer.getInteger("cadencia.workers", 2), 0, 6);
	private static final Workers WORKERS = new Workers(THREADS);
	private static @Nullable Batch<Sample, Summary> pending;

	private Reports() {
	}

	private record Sample(long[] intervals, long[] totals) {
		Summary summarize() {
			long[] sorted = this.intervals.clone();
			Arrays.sort(sorted);
			return new Summary(Frames.percentile(sorted, sorted.length, 50) / 1000,
				Frames.percentile(sorted, sorted.length, 95) / 1000, Frames.percentile(sorted, sorted.length, 99) / 1000,
				sorted[sorted.length - 1] / 1000, Frames.late(sorted, 60), Frames.late(sorted, 120), stages(this.totals, sorted.length));
		}
	}

	private record Summary(long median, long p95, long p99, long max, long late60, long late120, String stages) {
	}

	private static String stages(final long[] totals, final int frames) {
		StringBuilder line = new StringBuilder();
		for (Stage stage : Stage.values()) {
			line.append(' ').append(stage).append('=').append(totals[stage.ordinal()] / frames / 1000);
		}

		return line.toString();
	}

	static void start(final Batch.Scope scope, final int views, final int count, final long[][] intervals, final long[][] totals) {
		cancel();
		pending = new Batch<>(WORKERS, scope);
		for (int view = 0; view <= views; view++) {
			Sample snapshot = new Sample(Arrays.copyOf(intervals[view], count), totals[view].clone());
			pending.submit(view, snapshot, Sample::summarize);
		}
	}

	static void finish(final Batch.Scope scope, final int views, final Frames.Window window) {
		if (pending == null) {
			return;
		}

		var results = pending.finish(scope, Sample::summarize);
		pending = null;
		if (results.isEmpty()) {
			return;
		}

		Summary frame = results.getFirst().value();
		LOGGER.info("[Cadencia] REUSE batches={} indices={}", window.batches(), window.indices());
		LOGGER.info("[Cadencia] FRAME n={} views={} fps={} p50us={} p95us={} p99us={} maxUs={} cpuUs={}",
			window.count(), views, Math.round(1e9 * window.count() / window.elapsed()), frame.median(), frame.p95(), frame.p99(), frame.max(), window.cpu() < 0 ? -1 : window.cpu() / window.count() / 1000);
		LOGGER.info("[Cadencia] LATE per1000 over60Hz={} over120Hz={}", frame.late60(), frame.late120());
		LOGGER.info("[Cadencia] SLOWEST us={} msAgo={} us{}", frame.max(), (System.nanoTime() - window.slowestEnd()) / 1_000_000, stages(window.slowest(), 1));
		int completed = 0;
		for (Batch.Result<Summary> result : results) {
			Summary value = result.value();
			LOGGER.info("[Cadencia] STAGES view={} avgUs{}", result.view(), value.stages());
			if (result.view() != 0) {
				LOGGER.info("[Cadencia] VIEW view={} p50us={} p95us={} p99us={}", result.view(), value.median(), value.p95(), value.p99());
			}

			if (result.background()) {
				completed++;
			}
		}

		LOGGER.info("[Cadencia] JOBS workers={} completed={} fallback={}", THREADS, completed, results.size() - completed);
	}

	static void cancel() {
		if (pending != null) {
			pending.close();
			pending = null;
		}
	}

	static void shutdown() {
		cancel();
		WORKERS.close();
	}
}
