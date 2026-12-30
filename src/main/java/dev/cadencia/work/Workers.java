package dev.cadencia.work;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/** One budget across all views. Never block the producer for a free queue slot. */
public final class Workers implements AutoCloseable {
	private final @Nullable ThreadPoolExecutor executor;
	private boolean closed;

	public Workers(final int threads) {
		if (threads < 0 || threads > 6) {
			throw new IllegalArgumentException("Expected 0 to 6 workers");
		}

		this.executor = threads == 0 ? null : new ThreadPoolExecutor(
			threads, threads, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(threads * 4),
			Thread.ofPlatform().daemon().name("Cadencia-", 1).priority(Thread.NORM_PRIORITY - 1).factory()
		);
		if (this.executor != null) {
			this.executor.allowCoreThreadTimeOut(true);
		}
	}

	/** The caller already has an original rendering path. Never recompute inside the pool on a miss. */
	public <I, O> @Nullable Job<O> tryStart(final I snapshot, final Function<I, O> compute) {
		FutureTask<O> task = new FutureTask<>(() -> compute.apply(snapshot));
		return this.offer(task) ? new Job<>(this, task) : null;
	}

	public static final class Job<O> implements AutoCloseable {
		private final Workers pool;
		private final FutureTask<O> task;
		private boolean consumed;

		private Job(final Workers pool, final FutureTask<O> task) {
			this.pool = pool;
			this.task = task;
		}

		public @Nullable O takeReady() {
			if (this.consumed || this.pool.closed || this.task.state() != Future.State.SUCCESS) {
				this.close();
				return null;
			}

			this.consumed = true;
			return this.task.resultNow();
		}

		@Override
		public void close() {
			if (!this.consumed) {
				this.consumed = true;
				this.pool.discard(this.task);
			}
		}
	}

	boolean offer(final FutureTask<?> task) {
		if (this.executor == null || this.closed) {
			return false;
		}

		try {
			this.executor.execute(task);
			return true;
		} catch (RejectedExecutionException full) {
			return false;
		}
	}

	void discard(final FutureTask<?> task) {
		task.cancel(true);
		if (this.executor != null) {
			this.executor.remove(task);
		}
	}

	boolean closed() {
		return this.closed;
	}

	@Override
	public void close() {
		this.closed = true;
		if (this.executor != null) {
			for (Runnable waiting : this.executor.shutdownNow()) {
				if (waiting instanceof FutureTask<?> task) {
					task.cancel(false);
				}
			}
		}
	}
}
