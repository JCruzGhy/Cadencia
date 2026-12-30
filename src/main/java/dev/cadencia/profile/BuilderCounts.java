package dev.cadencia.profile;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;

/**
 * How many vertex builders each kind of thing opens, and for how many draws. One is enough for a draw, but only one can be open at a
 * time: what comes mixed closes it and opens another again and again.
 */
public final class BuilderCounts {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final Map<String, BuilderCounts> BY_FEATURE = new TreeMap<>();
	private static BuilderCounts current = of("other");

	private long opened;
	private long draws;

	private BuilderCounts() {
	}

	/** Until the next call, what is opened belongs to that. */
	public static void enter(final String feature) {
		current = of(feature);
	}

	private static BuilderCounts of(final String feature) {
		return BY_FEATURE.computeIfAbsent(feature, name -> new BuilderCounts());
	}

	public static void opened() {
		current.opened++;
	}

	public static void draw() {
		current.draws++;
	}

	/** @param frames how many the counts belong to, or 0 to forget them */
	static void reset(final int frames) {
		BY_FEATURE.forEach((feature, counts) -> {
			if (frames > 0 && counts.opened > 0) {
				LOGGER.info("[Cadencia] BUILDERS feature={} perFrame opened={} draws={}", feature, perFrame(counts.opened, frames), perFrame(counts.draws, frames));
			}

			counts.opened = 0;
			counts.draws = 0;
		});
	}

	private static String perFrame(final long total, final int frames) {
		return String.format(Locale.ROOT, "%.1f", (double)total / frames);
	}
}
