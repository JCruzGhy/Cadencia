package dev.couchcraft.dev;

import dev.cadencia.compat.entity_model_features.AnimationSwitch;
import dev.cadencia.render.ShadowsSwitch;

/**
 * A crowd with time stopped and long shadows, photographed with creatures worked out each time and once in each view, by turns. What differs
 * between two of the same kind is not Cadencia's doing: players go on breathing, so each turn waits for something else.
 */
final class CreatureScenes extends Steps {
	private static final int TURNS = 5;

	@Override
	void write() {
		this.at(100L, "no more messages", () -> Harness.command("gamerule send_command_feedback false"));
		this.at(1_200L, "a crowd that stands still", TurnsScenes::gather);
		this.at(100L, "the sun is low", () -> Harness.command("time set 500"));
		this.at(500L, "wait for it", () -> Harness.holdUntilStable("the crowd", 90_000L));
		this.at(50L, "wait for the terrain", () -> Harness.holdUntil("the terrain", 180_000L, PerformanceSuite::isTerrainBuilt));
		this.at(500L, "stop time", () -> Harness.command("tick freeze"));
		this.at(10_000L, "the last messages are gone", () -> { });
		for (int turn = 1; turn <= TURNS; turn++) {
			this.picture("creatures-each-" + turn, false, 2_500L + turn * 370L);
			this.picture("creatures-once-" + turn, true, 2_500L + turn * 610L);
		}

		this.at(100L, "time goes on", () -> Harness.command("tick unfreeze"));
	}

	private void picture(final String name, final boolean once, final long settling) {
		this.at(100L, name, () -> improve(once));
		this.capture(settling, name);
		this.at(700L, name + " is taken", () -> improve(true));
	}

	private static void improve(final boolean on) {
		AnimationSwitch.use(on, on);
		ShadowsSwitch.use(on);
	}
}
