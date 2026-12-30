package dev.cadencia.mixins;

import static org.junit.jupiter.api.Assertions.assertTrue;

import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("compat")
class CompatModsTest {
	@Test
	void runsWithTheRequestedMods() {
		FabricLoader loader = FabricLoader.getInstance();
		assertTrue(loader.isModLoaded("iris"));
		assertTrue(loader.isModLoaded("sodium"));
		assertTrue(loader.isModLoaded("fabric-api"));
		assertTrue(loader.isModLoaded("entity_model_features"));
		if (Boolean.getBoolean("cadencia.expectCouch")) {
			assertTrue(loader.isModLoaded("couchcraft"));
		}
	}
}
