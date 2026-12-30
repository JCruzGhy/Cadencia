package dev.couchcraft.dev;

import dev.cadencia.compat.FastItemsSwitch;
import dev.cadencia.item.SimplerItems;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * A crowd that doesn't move, with items among it, measured with each improvement by turns in the same game. Two games are never alike by a
 * millisecond, so this is for what saves less than that.
 */
final class TurnsScenes extends Steps {
	private static final List<String> ANIMALS = List.of("cow", "pig", "sheep", "chicken", "horse", "wolf", "villager", "rabbit");
	private static final List<String> ITEMS = List.of("beef", "stone", "diamond_sword", "leather", "white_wool", "apple", "oak_planks", "bone");
	private static final int ROUNDS = 3;
	private static final long TURN = 3_500L;

	private record Turn(String name, boolean groups, boolean fast) {
	}

	@Override
	void write() {
		List<Turn> turns = List.of(new Turn("none", false, false), new Turn("groups", true, false), new Turn("fast", false, true), new Turn("both", true, true));
		this.at(1_200L, "a crowd that stands still", TurnsScenes::gather);
		this.at(1_000L, "wait for it", () -> Harness.holdUntilStable("the crowd", 90_000L));
		this.at(3_000L, "it is warm", () -> Minecraft.getInstance().getFramerateLimitTracker().onInputReceived());
		for (int round = 0; round < ROUNDS; round++) {
			for (int i = 0; i < turns.size(); i++) {
				// Each round starts with another, or the last one would always be the warmest.
				Turn turn = turns.get((i + round) % turns.size());
				this.at(100L, turn.name(), () -> {
					Minecraft.getInstance().getFramerateLimitTracker().onInputReceived();
					SimplerItems.group(turn.groups());
					FastItemsSwitch.use(turn.fast());
				});
				this.measure(300L, "2p-turns-" + turn.name(), TURN);
			}
		}

		this.capture(100L, "turns");
	}

	private static void gather() {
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
