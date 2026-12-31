package dev.couchcraft.dev;

import dev.cadencia.compat.FastItemsSwitch;
import dev.cadencia.compat.entity_model_features.AnimationSwitch;
import dev.cadencia.item.SimplerItems;
import dev.cadencia.render.ShadowsSwitch;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * A crowd that doesn't move, with items among it, measured with each improvement by turns in the same game. Two games are never alike by a
 * millisecond, so this is for what saves less than that.
 */
final class TurnsScenes extends Steps {
	private static final List<String> ANIMALS = List.of("cow", "pig", "sheep", "chicken", "horse", "wolf", "villager", "rabbit");
	private static final List<String> ITEMS = List.of("beef", "stone", "diamond_sword", "leather", "white_wool", "apple", "oak_planks", "bone");
	private static final int ROUNDS = 8;
	private static final long TURN = 1_500L;
	/** Java compiles what it runs often, so the first seconds are slower whatever is on. */
	private static final long WARM_UP = 15_000L;

	private record Turn(String name, boolean items, boolean variables, boolean results, boolean shadows) {
	}

	@Override
	void write() {
		List<Turn> turns = List.of(
			new Turn("none", false, false, false, false), new Turn("items", true, false, false, false), new Turn("animations", false, true, false, false),
			new Turn("once", false, true, true, false), new Turn("shadows", false, true, true, true), new Turn("all", true, true, true, true)
		);
		this.at(1_200L, "a crowd that stands still", TurnsScenes::gather);
		this.at(1_000L, "wait for it", () -> Harness.holdUntilStable("the crowd", 90_000L));
		this.at(50L, "wait for the terrain", () -> Harness.holdUntil("the terrain", 180_000L, PerformanceSuite::isTerrainBuilt));
		for (Turn turn : turns) {
			this.at(WARM_UP / turns.size(), "warm up with " + turn.name(), () -> use(turn));
		}

		for (int round = 0; round < ROUNDS; round++) {
			for (int i = 0; i < turns.size(); i++) {
				// There and back, so that none of them is always the last and the warmest.
				Turn turn = turns.get(round % 2 == 0 ? i : turns.size() - 1 - i);
				this.at(50L, turn.name(), () -> use(turn));
				this.measure(200L, "2p-turns-" + turn.name(), TURN);
			}
		}

		this.capture(100L, "turns");
	}

	private static void use(final Turn turn) {
		Minecraft.getInstance().getFramerateLimitTracker().onInputReceived();
		SimplerItems.group(turn.items());
		FastItemsSwitch.use(turn.items());
		AnimationSwitch.use(turn.variables(), turn.results());
		ShadowsSwitch.use(turn.shadows());
	}

	static void gather() {
		Arena.clear();
		for (int i = 0; i < 120; i++) {
			Arena.summon(ANIMALS.get(i % ANIMALS.size()), i % 12 * 3 - 17, 0, i / 12 * 3 - 15, "NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[" + i * 37 + "f,0f]");
		}

		for (int i = 0; i < 60; i++) {
			Arena.summon("item", i % 10 * 3 - 14, 0, i / 10 * 5 - 13, "Item:{id:\"minecraft:" + ITEMS.get(i % ITEMS.size()) + "\",count:1},PickupDelay:32767s,Age:-32768s");
		}

		Arena.toViewpoint(0);
		Arena.toViewpoint(1);
	}
}
