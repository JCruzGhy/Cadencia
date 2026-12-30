package dev.cadencia.item;

/** Lets a script take the same picture with and without the simpler items. In this package to reach what the mod keeps to itself. */
public final class SimplerItems {
	private SimplerItems() {
	}

	public static void use(final boolean simpler) {
		ItemView.simpler = simpler;
	}

	public static void group(final boolean together) {
		ItemGroups.enabled = together;
	}
}
