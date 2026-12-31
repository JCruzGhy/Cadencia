package dev.cadencia.compat.reanimal;

import com.mojang.logging.LogUtils;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import org.slf4j.Logger;

/**
 * The colored light of glow sticks and jellyfish. The mod gives it to items while Minecraft writes them. Never load this class without it: ask
 * {@link dev.cadencia.compat.FastItems} instead.
 */
public final class GlowLight {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static boolean unknown;

	private GlowLight() {
	}

	/** Also when it can't be known, because another version of the mod does it in another way. */
	public static boolean mayReach(final ItemFeatureRenderer.Submit submit) {
		if (unknown) {
			return true;
		}

		try {
			return ColoredGlow.tintAtPose(submit.pose(), submit.lightCoords()) != ColoredGlow.WHITE;
		} catch (LinkageError e) {
			LOGGER.warn("[Cadencia] This version of Re:Animal is not known: items are written the usual way", e);
			unknown = true;
			return true;
		}
	}
}
