package dev.couchcraft.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Alternate script for the development harness. Its original performance script stays in the sibling checkout.
 * The harness requires this package and class name, creates the world and confines commands to that server.
 */
final class PerformanceSuite extends Suite {
	private static final long SAMPLE = 8_000L;
	private static final String STILL = "NoAI:1b,Silent:1b,PersistenceRequired:1b";
	private final VirtualPad host = new VirtualPad("Cadencia A");
	private final VirtualPad guest = new VirtualPad("Cadencia B");

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		this.at(500L, "prepare the test world", Arena::prepareWorld);
		this.at(1_500L, "a bare platform", Arena::clear);
		String items = System.getProperty("cadencia.itemScenes", "");
		if (items.equals("alone")) {
			this.include(new GalleryScenes(1));
			return;
		}

		this.join(this.guest);
		this.padForHost(this.host);
		this.at(100L, "both cameras face the middle", () -> {
			Arena.toViewpoint(0);
			Arena.toViewpoint(1);
		});
		this.at(200L, "P1 arrives", () -> Arena.holdForTeleport(0));
		this.at(200L, "P2 arrives", () -> Arena.holdForTeleport(1));
		switch (items) {
			case "home" -> {
				this.replace("house", HomeScenes::house);
				this.replace("ranch", HomeScenes::ranch);
			}
			case "gallery" -> this.include(new GalleryScenes(2));
			case "turns" -> this.include(new TurnsScenes());
			case "creatures" -> this.include(new CreatureScenes());
			default -> this.everywhere();
		}
	}

	private void everywhere() {

		this.scene("empty");
		this.replace("farm", PerformanceSuite::farm);
		this.replace("village", PerformanceSuite::village);
		this.replace("storage", PerformanceSuite::storage);
		this.replace("forest", PerformanceSuite::forest);
		this.at(200L, "rain on the same trees", () -> Harness.command("weather rain"));
		this.at(200L, "wait for rain", () -> Harness.holdUntil("rain at both cameras", 30_000L,
			() -> Players.is(0, game -> game.level.isRaining()) && Players.is(1, game -> game.level.isRaining())));
		this.scene("rain");
		this.at(100L, "clear night", () -> {
			Harness.command("weather clear");
			Harness.command("time set midnight");
		});
		this.replace("combat", PerformanceSuite::combat);
		this.explosions();
		// The crowd of Couchcraft's script, which measures it as soon as the world opens. Here Java has had minutes to warm up.
		this.replace("warm-creatures", PerformanceSuite::crowd);
		this.at(100L, "remove the crowd", Arena::clear);
		this.dimensions();
	}

	private void replace(final String name, final Runnable build) {
		this.at(100L, "remove the last scene", Arena::clear);
		this.at(1_200L, name, () -> {
			// Remove drops left by the previous population after the death animation.
			Arena.clear();
			build.run();
		});
		this.scene(name);
	}

	private void settle(final String name) {
		this.at(500L, "wait for " + name, () -> Harness.holdUntilStable(name, 90_000L));
		// A new world is built for minutes around whoever arrives, on many threads, and that is not what is measured.
		this.at(50L, "wait for the terrain", () -> Harness.holdUntil("the terrain", 180_000L, PerformanceSuite::isTerrainBuilt));
		// Stationary virtual pads do not reset Minecraft’s 60-second inactivity timer.
		this.at(50L, "start an active sample", () -> Minecraft.getInstance().getFramerateLimitTracker().onInputReceived());
	}

	static boolean isTerrainBuilt() {
		return Players.is(0, game -> game.levelRenderer.hasRenderedAllSections()) && Players.is(1, game -> game.levelRenderer.hasRenderedAllSections());
	}

	private void scene(final String name) {
		this.settle(name);
		this.measure(500L, "2p-" + name, SAMPLE);
		this.capture(100L, name);
	}

	private static void farm() {
		for (int i = 0; i < 120; i++) {
			Arena.summon("cow", i % 12 * 2 - 11, 0, i / 12 * 2 - 9, STILL);
		}
	}

	private static void crowd() {
		String[] animals = {"cow", "pig", "sheep", "chicken", "horse", "wolf", "villager", "rabbit"};
		Arena.build();
		for (int i = 0; i < 120; i++) {
			Arena.summon(animals[i % animals.length], i % 12 * 3 - 17, 0, i / 12 * 3 - 15, "PersistenceRequired:1b,Silent:1b");
		}
	}

	private static void village() {
		for (int x = -12; x <= 12; x += 8) {
			Arena.fill(x - 2, 0, 9, x + 2, 3, 13, "oak_planks");
			Arena.fill(x - 1, 0, 9, x + 1, 2, 12, "air");
			Arena.fill(x - 3, 4, 8, x + 3, 4, 14, "spruce_slab");
			Arena.set(x, 0, 12, "lectern");
		}

		for (int i = 0; i < 32; i++) {
			Arena.summon("villager", i % 8 * 3 - 10, 0, i / 8 * 3 - 5, "Silent:1b,PersistenceRequired:1b");
		}
	}

	private static void storage() {
		for (int x = -12; x <= 12; x += 2) {
			for (int y = 0; y < 5; y++) {
				Arena.set(x, y, 4, "chest[facing=north]");
			}

			Arena.set(x, 0, 0, "redstone_block");
			Arena.set(x, 1, 0, "redstone_lamp");
			Arena.set(x, 0, -1, "piston[facing=up]");
		}
	}

	private static void forest() {
		Arena.fill(-20, -1, -20, 20, -1, 20, "grass_block");
		for (int x = -12; x <= 12; x += 5) {
			for (int z = -10; z <= 15; z += 5) {
				Arena.fill(x - 2, 4, z - 2, x + 2, 6, z + 2, "oak_leaves[persistent=true]");
				Arena.fill(x, 0, z, x, 4, z, "oak_log");
			}
		}
	}

	private static void combat() {
		for (int i = 0; i < 6; i++) {
			Arena.summon("iron_golem", i * 4 - 10, 0, -4, "Invulnerable:1b");
		}

		for (int i = 0; i < 36; i++) {
			Arena.summon("zombie", i % 12 * 2 - 11, 0, 3 + i / 12 * 2, "PersistenceRequired:1b");
		}
	}

	private void explosions() {
		this.at(100L, "clear the arena", Arena::clear);
		this.at(1_200L, "restore daylight", () -> {
			Arena.clear();
			Harness.command("time set 6000");
		});
		this.settle("explosions");
		this.at(500L, "start measuring bursts", () -> FrameTimes.begin("2p-explosions"));
		for (int i = 0; i < 6; i++) {
			int x = i % 3 * 8 - 8;
			int z = i / 3 * 8 - 4;
			this.at(1_000L, "one charge", () -> Arena.summon("tnt", x, 0, z, "fuse:12s"));
		}

		this.capture(750L, "explosions");
		this.at(1_250L, "end bursts", FrameTimes::end);
		this.at(100L, "both clients see a crater", () -> {
			for (int slot = 0; slot < 2; slot++) {
				Checks.check("crater-" + slot, Players.is(slot, game -> game.level.getBlockState(Arena.at(0, -1, 4)).isAir()), "floor removed");
			}
		});
	}

	private void dimensions() {
		this.at(100L, "P2 travels to the Nether", () -> {
			Harness.command("execute in minecraft:the_nether run fill -6 60 -6 6 66 6 minecraft:air");
			Harness.command("execute in minecraft:the_nether run fill -6 59 -6 6 59 6 minecraft:glowstone");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0.5 60 0.5 facing 10 63 0.5");
		});
		this.at(200L, "wait for the room", () -> Harness.holdUntil("guest in Nether", 90_000L,
			() -> Players.is(1, game -> game.level != null && game.level.dimension() == Level.NETHER && game.level.getBlockState(new BlockPos(0, 59, 0)).is(Blocks.GLOWSTONE))));
		this.waitForPlayers(2);
		this.scene("dimensions");
		this.at(100L, "check both dimensions", () -> {
			Players.checkDimension(0, Level.OVERWORLD);
			Players.checkDimension(1, Level.NETHER);
		});
	}
}
