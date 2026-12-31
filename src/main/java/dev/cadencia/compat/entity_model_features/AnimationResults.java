package dev.cadencia.compat.entity_model_features;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

/**
 * What the animations of a creature gave the first time they ran. The mod runs them when Minecraft notes the creature down, so that what it
 * wears knows where to go, and again when it draws it, with the same values. They are kept in the render state, which is a new one for
 * each view, each shadow and each frame: they can't reach another player, nor be old. Render thread only.
 */
public final class AnimationResults {
	/** The game never changes it. The development scripts do. */
	static boolean enabled = !Boolean.getBoolean("cadencia.disableReuse");
	private static @Nullable Object applied;

	/** A creature has a model or two, so looking through them all is quicker than a table. */
	private final Map<Object, Object> byAnimation = new Reference2ObjectArrayMap<>(2);

	/** Null if this creature has to be animated each time: the hands in first person share one state for the whole game. */
	public static @Nullable AnimationResults of(final @Nullable EMFEntityRenderState creature) {
		return enabled && creature instanceof HoldsAnimationResults holder && !creature.isFirstPersonHand() && !creature.isManualPlayerState()
			? holder.cadencia$results() : null;
	}

	/** @param values what the animation starts from. It leaves its result in the same object */
	public void remember(final Object animation, final Object values) {
		this.byAnimation.put(animation, values);
	}

	/** @return whether it had already run, and its result is in place again. If not, it has to run */
	public boolean applyAgain(final Object animation, final Runnable application) {
		Object result = this.byAnimation.get(animation);
		if (result == null) {
			return false;
		}

		applied = result;
		try {
			application.run();
		} finally {
			applied = null;
		}

		return true;
	}

	/** The one that is being put in place, or null when it is the mod that does it. */
	public static @Nullable Object applied() {
		return applied;
	}
}
