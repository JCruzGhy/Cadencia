package dev.cadencia.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cadencia.profile.RenderJobs;
import dev.cadencia.work.Workers;
import java.util.Arrays;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Original emission of the first half gives the worker time to rotate the second half. */
public final class ParticleCorners implements AutoCloseable {
	private static final int STRIDE = 12;
	private final int first;
	private final float[] input;
	private final Workers.Job<float[]> job;
	private int next;
	private int emitted;
	private float @Nullable [] corners;

	private ParticleCorners(final int first, final float[] input, final Workers.Job<float[]> job) {
		this.first = first;
		this.input = input;
		this.job = job;
	}

	public static @Nullable ParticleCorners start(final Workers pool, final float[] values, final int count) {
		if (count < 256 || count > 32768 || values.length < count * STRIDE) {
			return null;
		}

		RenderJobs.PARTICLES.offer();
		int first = count / 2;
		float[] copy = Arrays.copyOfRange(values, first * STRIDE, count * STRIDE);
		var job = pool.tryStart(copy, ParticleCorners::rotate);
		return job == null ? null : new ParticleCorners(first, copy, job);
	}

	static float[] rotate(final float[] input) {
		float[] output = new float[input.length];
		Quaternionf rotation = new Quaternionf();
		Vector3f vertex = new Vector3f();
		for (int i = 0; i < input.length; i += STRIDE) {
			rotation.set(input[i + 3], input[i + 4], input[i + 5], input[i + 6]);
			for (int corner = 0; corner < 4; corner++) {
				vertex.set(corner < 2 ? 1 : -1, corner == 0 || corner == 3 ? -1 : 1, 0);
				vertex.rotate(rotation).mul(input[i + 7]).add(input[i], input[i + 1], input[i + 2]);
				int dest = i + corner * 3;
				output[dest] = vertex.x;
				output[dest + 1] = vertex.y;
				output[dest + 2] = vertex.z;
			}
		}

		return output;
	}

	/** Called inside the original storage visitor, after Iris has restored this particle's ID. */
	public boolean emit(final VertexConsumer builder, final float x, final float y, final float z,
		final float qx, final float qy, final float qz, final float qw, final float scale,
		final float u0, final float u1, final float v0, final float v1, final int color, final int light) {
		int i = (this.next++ - this.first) * STRIDE;
		if (i == 0) {
			this.corners = this.job.takeReady();
		}

		float[] positions = this.corners;
		if (positions == null || i < 0 || i >= positions.length
			|| this.input[i] != x || this.input[i + 1] != y || this.input[i + 2] != z
			|| this.input[i + 3] != qx || this.input[i + 4] != qy || this.input[i + 5] != qz
			|| this.input[i + 6] != qw || this.input[i + 7] != scale) {
			return false;
		}

		for (int corner = 0; corner < 4; corner++) {
			int p = i + corner * 3;
			builder.addVertex(positions[p], positions[p + 1], positions[p + 2])
				.setUv(corner < 2 ? u1 : u0, corner == 0 || corner == 3 ? v1 : v0).setColor(color).setLight(light);
		}

		this.emitted++;
		return true;
	}

	@Override
	public void close() {
		this.job.close();
		if (this.emitted > 0) {
			RenderJobs.PARTICLES.used(this.emitted);
		}
	}
}
