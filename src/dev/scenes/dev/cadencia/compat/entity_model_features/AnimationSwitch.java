package dev.cadencia.compat.entity_model_features;

/** Lets a script measure with and without what Cadencia does with animations. */
public final class AnimationSwitch {
	private AnimationSwitch() {
	}

	public static void use(final boolean remember) {
		AnimationVariables.enabled = remember;
	}
}
