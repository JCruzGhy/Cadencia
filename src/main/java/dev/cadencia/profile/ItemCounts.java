package dev.cadencia.profile;

import com.mojang.logging.LogUtils;
import java.util.Locale;
import org.slf4j.Logger;

/** How many layers of items are written and with how many faces, in the picture and in the shadows of all the views. */
public enum ItemCounts {
	PICTURE, SHADOWS;

	private static final Logger LOGGER = LogUtils.getLogger();
	private long layers;
	private long faces;

	public void add(final int written) {
		this.layers++;
		this.faces += written;
	}

	/** @param frames how many the counts belong to, or 0 to forget them */
	static void reset(final int frames) {
		for (ItemCounts pass : values()) {
			if (frames > 0) {
				LOGGER.info("[Cadencia] ITEMS pass={} perFrame layers={} faces={}", pass, perFrame(pass.layers, frames), perFrame(pass.faces, frames));
			}

			pass.layers = 0;
			pass.faces = 0;
		}
	}

	private static String perFrame(final long total, final int frames) {
		return String.format(Locale.ROOT, "%.1f", (double)total / frames);
	}
}
