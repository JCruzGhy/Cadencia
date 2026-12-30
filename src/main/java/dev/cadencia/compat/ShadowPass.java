package dev.cadencia.compat;

import dev.cadencia.compat.iris.IrisShadows;
import net.fabricmc.loader.api.FabricLoader;

/** Whether what is being prepared now goes to a shadow map. Minecraft has none of its own. */
public final class ShadowPass {
	private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

	private ShadowPass() {
	}

	public static boolean isActive() {
		return IRIS && IrisShadows.areBeingDrawn();
	}
}
