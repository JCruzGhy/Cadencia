package dev.couchcraft.dev;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;

/** Two places of a normal game, to know what items cost away from the arena, which is full on purpose. */
final class HomeScenes {
	private static final List<String> LABELS = List.of("iron_ingot", "gold_ingot", "diamond", "coal", "redstone", "wheat", "bread", "apple",
		"stick", "string", "bone", "arrow", "ender_pearl", "emerald", "book", "compass");
	private static final List<String> DROPS = List.of("egg", "egg", "egg", "feather", "beef", "leather", "white_wool", "wheat_seeds");
	private static final List<String> ANIMALS = List.of("cow", "sheep", "pig", "chicken");
	private static final int WEST = 4;
	private static final int NORTH = 2;

	private HomeScenes() {
	}

	/** A room with sixteen labels over its chests and four armour stands, and both players in it. */
	static void house() {
		Arena.fill(-7, -1, -6, 7, -1, 6, "spruce_planks");
		Arena.fill(-7, 0, -6, 7, 4, 6, "oak_planks");
		Arena.fill(-6, 0, -5, 6, 3, 5, "air");
		Arena.fill(-3, 1, -6, 3, 2, -6, "glass");
		Arena.fill(7, 1, -2, 7, 2, 2, "glass");
		for (int x = -5; x <= 5; x++) {
			Arena.set(x, 0, 5, "chest[facing=north]");
			Arena.set(x, 1, 5, "barrel[facing=north]");
		}

		for (int i = 0; i < LABELS.size(); i++) {
			frame(i % 8 - 4, 2 + i / 8, 5, NORTH, LABELS.get(i));
		}

		String[] metals = {"iron", "golden", "diamond", "netherite"};
		for (int i = 0; i < metals.length; i++) {
			Arena.summon("armor_stand", -5, 0, i * 2 - 4, stand(metals[i]));
		}

		String[] furniture = {"crafting_table", "furnace[facing=south]", "bookshelf", "bookshelf", "enchanting_table", "smithing_table"};
		for (int i = 0; i < furniture.length; i++) {
			Arena.set(i - 2, 0, -5, furniture[i]);
		}

		Arena.set(-3, 3, 0, "lantern[hanging=true]");
		Arena.set(3, 3, 0, "lantern[hanging=true]");
		hold(0, "diamond_pickaxe");
		hold(1, "diamond_sword");
		Arena.teleport(0, 0.5, 0.0, -3.0, 0.0, 2.0, 5.5);
		Arena.teleport(1, 5.5, 0.0, -1.5, -4.0, 1.2, 1.5);
	}

	/** Thirty animals in four pens, with what they drop and four labels on the barn. */
	static void ranch() {
		Arena.fill(-20, -1, -20, 20, -1, 20, "grass_block");
		Arena.fill(-9, 0, -7, 9, 0, 7, "oak_fence");
		for (int pen = 0; pen < ANIMALS.size(); pen++) {
			int x = pen % 2 * 9 - 8;
			int z = pen / 2 * 7 - 6;
			Arena.fill(x, 0, z, x + 7, 0, z + 5, "air");
			for (int i = 0; i < (pen < 2 ? 8 : 7); i++) {
				Arena.summon(ANIMALS.get(pen), x + 1 + i % 4 * 2 - i / 4, 0, z + 1 + i / 4 * 3, "PersistenceRequired:1b,Silent:1b");
			}
		}

		Arena.fill(11, 0, -5, 16, 4, 5, "spruce_planks");
		for (int i = 0; i < ANIMALS.size(); i++) {
			frame(10, 1, i * 2 - 3, WEST, List.of("beef", "white_wool", "porkchop", "egg").get(i));
		}

		for (int i = 0; i < DROPS.size(); i++) {
			Arena.summon("item", i % 4 * 4 - 6, 0, i / 4 * 7 - 4, "Item:{id:\"minecraft:" + DROPS.get(i) + "\",count:1},PickupDelay:32767s,Age:-32768s");
		}

		hold(0, "wheat");
		hold(1, "shears");
		Arena.teleport(0, 0.5, 0.0, -9.0, 0.5, 0.5, 0.5);
		Arena.teleport(1, -10.5, 0.0, 1.5, 0.5, 0.5, 0.5);
	}

	private static void hold(final int slot, final String item) {
		Harness.command("item replace entity " + Players.name(slot) + " weapon.mainhand with minecraft:" + item);
	}

	private static String stand(final String metal) {
		return String.format(
			Locale.ROOT,
			"ShowArms:1b,Rotation:[-90f,0f],equipment:{head:{id:\"%1$s_helmet\",count:1},chest:{id:\"%1$s_chestplate\",count:1},"
				+ "legs:{id:\"%1$s_leggings\",count:1},feet:{id:\"%1$s_boots\",count:1},mainhand:{id:\"%1$s_sword\",count:1}}",
			metal
		);
	}

	/** It needs its position in the data too: summon reads it first, and the block has to be near the entity. */
	private static void frame(final int x, final int y, final int z, final int facing, final String item) {
		BlockPos pos = Arena.at(x, y, z);
		Arena.summon("item_frame", x, y, z, String.format(
			Locale.ROOT, "Pos:[%1$dd,%2$dd,%3$dd],block_pos:[I;%1$d,%2$d,%3$d],Facing:%4$db,Item:{id:\"minecraft:%5$s\",count:1}",
			pos.getX(), pos.getY(), pos.getZ(), facing, item
		));
	}
}
