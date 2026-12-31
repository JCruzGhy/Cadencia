package dev.cadencia.compat.entity_model_features;

/** Lets a script measure with and without what Cadencia does with animations. */
public final class AnimationSwitch {
	private AnimationSwitch() {
	}

	/** @param variables whether they are asked for once in each animation. @param results whether each one runs once in each view */
	public static void use(final boolean variables, final boolean results) {
		AnimationVariables.enabled = variables;
		AnimationResults.enabled = results;
	}
}
