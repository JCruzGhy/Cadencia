package dev.cadencia.compat.iris;

import net.irisshaders.iris.api.v0.IrisApi;

/** Only its public API. Never load this class without Iris: ask {@link dev.cadencia.compat.ShadowPass} instead. */
public final class IrisShadows {
	private IrisShadows() {
	}

	public static boolean hasShaderPack() {
		return IrisApi.getInstance().isShaderPackInUse();
	}

	public static boolean areBeingDrawn() {
		return IrisApi.getInstance().isRenderingShadowPass();
	}
}
