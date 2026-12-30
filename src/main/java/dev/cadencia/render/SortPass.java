package dev.cadencia.render;

import dev.cadencia.profile.RenderJobs;
import dev.cadencia.work.ClientWork;
import dev.cadencia.work.Workers;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.jspecify.annotations.Nullable;

/** One drain call, including its exceptional exit. No camera or phase reference reaches a worker. */
public final class SortPass implements AutoCloseable {
	public interface Source {
		FloatList cadencia$distances();
	}

	private record Pending(float[] copy, Workers.Job<int[]> job) {
	}

	private static final ThreadLocal<SortPass> CURRENT = new ThreadLocal<>();
	private final @Nullable SortPass previous = CURRENT.get();
	private final Map<Source, Pending> pending = new IdentityHashMap<>();

	public SortPass() {
		CURRENT.set(this);
	}

	public void schedule(final SubmitNodeStorage storage) {
		for (SubmitNodeCollection collection : storage.getSubmitsPerOrder().values()) {
			if (collection.translucentBlocksAndItems instanceof Source source) {
				this.offer(source, ClientWork.POOL);
			}
		}
	}

	void offer(final Source source, final Workers workers) {
		FloatList values = source.cadencia$distances();
		if (values.size() < 256 || values.size() > 65536 || this.pending.size() >= 6 || this.pending.containsKey(source)) {
			return;
		}

		RenderJobs.ITEMS.offer();
		float[] copy = values.toFloatArray();
		var job = workers.tryStart(copy, SortPass::order);
		if (job != null) {
			this.pending.put(source, new Pending(copy, job));
		}
	}

	static int[] order(final float[] values) {
		int[] result = new int[values.length];
		for (int i = 0; i < result.length; i++) {
			result[i] = i;
		}

		IntArrays.unstableSort(result, (left, right) -> {
			int distance = Float.compare(values[right], values[left]);
			return distance == 0 ? Integer.compare(left, right) : distance;
		});
		return result;
	}

	public static int @Nullable [] take(final Source source) {
		SortPass pass = CURRENT.get();
		Pending pending = pass == null ? null : pass.pending.remove(source);
		if (pending == null) {
			return null;
		}

		int[] result = pending.job().takeReady();
		FloatList values = source.cadencia$distances();
		if (result == null || result.length != values.size()) {
			return null;
		}

		for (int i = 0; i < result.length; i++) {
			if (Float.compare(values.getFloat(i), pending.copy()[i]) != 0) {
				return null;
			}
		}

		RenderJobs.ITEMS.used(result.length);
		return result;
	}

	@Override
	public void close() {
		for (Pending entry : this.pending.values()) {
			entry.job().close();
		}

		this.pending.clear();
		if (this.previous == null) {
			CURRENT.remove();
		} else {
			CURRENT.set(this.previous);
		}
	}
}
