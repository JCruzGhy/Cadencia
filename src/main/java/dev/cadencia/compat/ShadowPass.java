package dev.cadencia.compat;

import dev.cadencia.compat.iris.IrisShadows;
import net.fabricmc.loader.api.FabricLoader;

/** Whether what is being prepared now goes to a shadow map. Minecraft has none of its own. */
public final class ShadowPass {
	private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

	private ShadowPass() {
	}

	/** Whether each view has shadows of its own, drawn after its picture is extracted. */
	public static boolean areDrawn() {
		return IRIS && IrisShadows.hasShaderPack();
	}

	public static boolean isActive() {
		return IRIS && IrisShadows.areBeingDrawn();
	}
}
