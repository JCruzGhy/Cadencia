package dev.cadencia.work;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * One frame and pass, split into independent pieces. Only the owner submits, collects and cancels.
 * Both functions must read isolated input without changing it. A late task can overlap its fallback.
 */
public final class Batch<I, O> implements AutoCloseable {
	public record Scope(long generation, long frame, String pass) {
	}

	public record Result<O>(int view, O value, boolean background) {
	}

	private record Piece<I, O>(int view, I input, @Nullable FutureTask<O> task) {
	}

	private final Thread owner = Thread.currentThread();
	private final Workers workers;
	private final Scope scope;
	private final List<Piece<I, O>> pieces = new ArrayList<>();
	private boolean closed;

	public Batch(final Workers workers, final Scope scope) {
		this.workers = workers;
		this.scope = scope;
	}

	public void submit(final int view, final I snapshot, final Function<I, O> compute) {
		this.checkOwner();
		if (this.closed || this.workers.closed()) {
			throw new IllegalStateException("Batch is closed");
		}

		FutureTask<O> task = new FutureTask<>(() -> compute.apply(snapshot));
		this.pieces.add(new Piece<>(view, snapshot, this.workers.offer(task) ? task : null));
	}

	/** Consume exactly once, in submission order. A stale batch must never even call the fallback. */
	public List<Result<O>> finish(final Scope current, final Function<I, O> fallback) {
		this.checkOwner();
		try {
			if (this.closed || this.workers.closed() || !this.scope.equals(current)) {
				return List.of();
			}

			List<Result<O>> results = new ArrayList<>(this.pieces.size());
			for (Piece<I, O> piece : this.pieces) {
				FutureTask<O> task = piece.task();
				if (task != null && task.state() == Future.State.SUCCESS) {
					results.add(new Result<>(piece.view(), task.resultNow(), true));
				} else {
					if (task != null) {
						this.workers.discard(task);
					}

					results.add(new Result<>(piece.view(), fallback.apply(piece.input()), false));
				}
			}

			return results;
		} finally {
			this.close();
		}
	}

	private void checkOwner() {
		if (Thread.currentThread() != this.owner) {
			throw new IllegalStateException("Only the batch owner may publish results");
		}
	}

	@Override
	public void close() {
		this.checkOwner();
		this.closed = true;
		for (Piece<I, O> piece : this.pieces) {
			if (piece.task() != null && !piece.task().isDone()) {
				this.workers.discard(piece.task());
			}
		}

		this.pieces.clear();
	}
}
