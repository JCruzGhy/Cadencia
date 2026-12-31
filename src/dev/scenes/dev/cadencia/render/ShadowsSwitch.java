package dev.cadencia.render;

/** Lets a script measure with and without extracting creatures again for their shadows. */
public final class ShadowsSwitch {
	private ShadowsSwitch() {
	}

	public static void use(final boolean reuse) {
		ExtractedCreatures.enabled = reuse;
	}
}
