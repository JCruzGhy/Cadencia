package dev.cadencia.dev;

import com.mojang.logging.LogUtils;
import dev.cadencia.profile.Frames;
import net.fabricmc.api.ClientModInitializer;

public final class Diagnostics implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LogUtils.getLogger().info("[Cadencia/dev] Frame profiling enabled={}", Frames.ENABLED);
	}
}
