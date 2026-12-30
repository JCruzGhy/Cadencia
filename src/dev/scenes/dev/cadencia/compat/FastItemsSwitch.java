package dev.cadencia.compat;

/** Lets a script take the same picture with and without the fast way to write items. */
public final class FastItemsSwitch {
	private FastItemsSwitch() {
	}

	public static void use(final boolean fast) {
		FastItems.enabled = fast;
	}
}
