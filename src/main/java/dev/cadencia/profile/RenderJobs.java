package dev.cadencia.profile;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/** Eligible batches and actual use. Updated only by the caller, including when a queue is full. */
public enum RenderJobs {
	PARTICLES, ITEMS;

	private static final Logger LOGGER = LogUtils.getLogger();
	private long offered;
	private long used;
	private long elements;

	public void offer() {
		if (Frames.ENABLED) {
			this.offered++;
		}
	}

	public void used(final int count) {
		if (Frames.ENABLED) {
			this.used++;
			this.elements += count;
		}
	}

	static void reset(final boolean report) {
		for (RenderJobs type : values()) {
			if (report && type.offered != 0) {
				LOGGER.info("[Cadencia] GEOMETRY kind={} offered={} used={} elements={}", type, type.offered, type.used, type.elements);
			}

			type.offered = 0;
			type.used = 0;
			type.elements = 0;
		}
	}
}
