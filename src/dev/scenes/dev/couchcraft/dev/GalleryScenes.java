package dev.couchcraft.dev;

import dev.cadencia.compat.FastItemsSwitch;
import dev.cadencia.item.SimplerItems;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/**
 * The same items at eight distances with time stopped, photographed as Minecraft draws them and with simpler sides, two times by turns.
 * What differs between two of the same kind is not Cadencia's doing. With Re:Animal, a glow stick lies among the nearest ones.
 */
final class GalleryScenes extends Steps {
	private static final List<String> ITEMS = List.of("diamond_sword", "beef", "apple", "string", "fishing_rod", "leather_chestplate", "potion", "bow");
	/** The simpler sides come in a little before 6, 12 and 24 blocks for those of half a block, and twice as far for the large ones. */
	private static final double[] DISTANCES = {2.5, 4.0, 6.5, 9.0, 12.5, 18.0, 25.0, 34.0};
	private static final int START = -21;
	private static final double EYES = 1.62;
	private final int players;

	GalleryScenes(final int players) {
		this.players = players;
	}

	@Override
	void write() {
		// The messages of the commands would cover part of the pictures.
		this.at(100L, "no more messages", () -> Harness.command("gamerule send_command_feedback false"));
		this.at(1_200L, "hang the items", this::hang);
		this.at(500L, "wait for them", () -> Harness.holdUntilStable("the gallery", 90_000L));
		this.at(500L, "stop time", () -> Harness.command("tick freeze"));
		this.at(10_000L, "the last messages are gone", () -> { });
		if (FabricLoader.getInstance().isModLoaded("iris")) {
			this.at(500L, "without shaders", () -> IrisControl.setEnabled(false));
			this.pictures("plain", 1_000L);
			this.at(100L, "with shaders", () -> IrisControl.setEnabled(true));
			this.pictures("shaders", 3_000L);
			if (FabricLoader.getInstance().isModLoaded("reanimal")) {
				// By day its light is not seen.
				this.at(100L, "night falls", () -> Harness.command("time set midnight"));
				this.pictures("glow", 3_000L);
			}
		} else {
			this.pictures("plain", 1_000L);
			this.at(100L, "reload the resources", () -> {
				CompletableFuture<Void> reload = Minecraft.getInstance().reloadResourcePacks();
				Harness.holdUntil("the resources", 90_000L, reload::isDone);
			});
			this.pictures("reloaded", 1_000L);
		}

		this.at(100L, "time goes on", () -> Harness.command("tick unfreeze"));
	}

	private void pictures(final String name, final long settling) {
		this.at(500L, "wait for " + name, () -> Harness.holdUntilStable(name, 90_000L));
		for (int turn = 1; turn <= 2; turn++) {
			this.picture(name + "-full-" + turn, false, settling);
			this.picture(name + "-simpler-" + turn, true, settling);
		}
	}

	private void picture(final String name, final boolean simpler, final long settling) {
		this.at(100L, name, () -> improve(simpler));
		this.capture(settling, name);
		this.at(700L, name + " is taken", () -> improve(true));
	}

	/** Everything Cadencia does with items, or nothing. */
	private static void improve(final boolean on) {
		SimplerItems.use(on);
		SimplerItems.group(on);
		FastItemsSwitch.use(on);
	}

	private void hang() {
		Arena.clear();
		Harness.command("time set 2000");
		for (int row = 0; row < DISTANCES.length; row++) {
			double distance = DISTANCES[row];
			double height = EYES + Math.tan(Math.toRadians(row * 5 - 20)) * distance;
			for (int i = 0; i < ITEMS.size(); i++) {
				double side = Math.tan(Math.toRadians(i * 10 - 35)) * distance;
				BlockPos origin = Arena.at(0, 0, START);
				Harness.command(String.format(
					Locale.ROOT, "summon minecraft:item_display %.3f %.3f %.3f {Rotation:[%df,0f],item:{id:\"minecraft:%s\",count:1},item_display:\"%s\"}",
					origin.getX() + 0.5 + side, origin.getY() + Math.max(0.3, height), origin.getZ() + 0.5 + distance, i * 47 + row * 20, ITEMS.get(i),
					i % 2 == 0 ? "ground" : "fixed"
				));
			}
		}

		if (FabricLoader.getInstance().isModLoaded("reanimal")) {
			BlockPos light = Arena.at(1, 1, START + 5);
			Harness.command("summon reanimal:glow_stick " + light.getX() + " " + light.getY() + " " + light.getZ() + " {Item:{id:\"reanimal:glow_stick_magenta\",count:1}}");
		}

		Arena.teleport(0, 0.5, 0.0, START + 0.5, 0.5, EYES, 0.5);
		if (this.players > 1) {
			Arena.teleport(1, 14.5, 0.0, START + 4.5, 0.5, EYES + 0.5, -8.5);
		}
	}
}
