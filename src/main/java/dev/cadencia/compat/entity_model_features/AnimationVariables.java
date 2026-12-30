package dev.cadencia.compat.entity_model_features;

import java.util.Map;
import org.jspecify.annotations.Nullable;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

/**
 * The variables of the creature that is being animated. An animation reads and writes dozens, and the mod asks the creature for all of them
 * again each time. They are always the same ones while it lasts. Render thread only.
 */
public final class AnimationVariables {
	/** The game never changes it. The development scripts do. */
	static boolean enabled = !Boolean.getBoolean("cadencia.disableReuse");
	private static @Nullable EMFEntityRenderState animated;
	private static @Nullable Map<String, Float> variables;

	private AnimationVariables() {
	}

	/** Runs the animation of that creature. Another one can start inside. */
	public static void during(final @Nullable EMFEntityRenderState creature, final Runnable animation) {
		if (!enabled || creature == null) {
			animation.run();
			return;
		}

		EMFEntityRenderState outerCreature = animated;
		Map<String, Float> outerVariables = variables;
		animated = creature;
		variables = creature.variableMap();
		try {
			animation.run();
		} finally {
			animated = outerCreature;
			variables = outerVariables;
		}
	}

	/** Null when they are not at hand. */
	public static @Nullable Map<String, Float> of(final EMFEntityRenderState creature) {
		return creature == animated ? variables : null;
	}
}
