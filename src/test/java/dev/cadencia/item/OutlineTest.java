package dev.cadencia.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.cadencia.item.Outline.Edge;
import dev.cadencia.item.Outline.Side;
import dev.cadencia.item.Outline.Strip;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OutlineTest {
	@Test
	void aFullSquareHasOneSideOnEachEdge() {
		BitSet opaque = new BitSet();
		opaque.set(0, 128 * 128);
		assertEquals(Set.of(
			side(Edge.TOP, 0, 0, 128, 0), side(Edge.BOTTOM, 128, 0, 128, 127),
			side(Edge.LEFT, 0, 0, 128, 0), side(Edge.RIGHT, 128, 0, 128, 127)
		), Set.copyOf(Outline.sides(List.of(new Outline(opaque, 128, 128)), 8)));
	}

	@Test
	void aSmallDrawingMadeLargerKeepsItsExactSides() {
		Random random = new Random(26);
		for (int run = 0; run < 50; run++) {
			BitSet small = new BitSet();
			for (int i = 0; i < 16 * 16; i++) {
				small.set(i, random.nextInt(3) > 0);
			}

			BitSet large = new BitSet();
			for (int i = 0; i < 128 * 128; i++) {
				large.set(i, small.get(i % 128 / 8 + i / 128 / 8 * 16));
			}

			Set<Side> expected = new HashSet<>();
			for (Side side : Outline.sides(List.of(new Outline(small, 16, 16)), 1)) {
				boolean far = side.edge() == Edge.BOTTOM || side.edge() == Edge.RIGHT;
				int line = side.line() * 8;
				expected.add(side(side.edge(), line, side.from() * 8, side.to() * 8, far ? line - 1 : line));
			}

			assertEquals(expected, Set.copyOf(Outline.sides(List.of(new Outline(large, 128, 128)), 8)));
		}
	}

	@Test
	void edgesMoveHalfACellAtMost() {
		for (int edge = 0; edge <= 24; edge++) {
			BitSet opaque = new BitSet();
			for (int y = edge; y < 32; y++) {
				opaque.set(y * 32, (y + 1) * 32);
			}

			int filled = edge;
			List<Side> sides = Outline.sides(List.of(new Outline(opaque, 32, 32)), 8);
			sides.stream().filter(side -> side.edge() == Edge.TOP).forEach(side -> assertTrue(Math.abs(side.line() - filled) <= 4, side.toString()));
			assertEquals(4, sides.size());
		}
	}

	@Test
	void aLineThinnerThanACellIsNotBroken() {
		BitSet opaque = new BitSet();
		for (int i = 0; i < 126; i++) {
			opaque.set(i + i * 128, i + i * 128 + 2);
		}

		for (int cell : new int[]{2, 4, 8}) {
			BitSet rows = new BitSet();
			Outline.sides(List.of(new Outline(opaque, 128, 128)), cell).stream().filter(side -> side.edge() == Edge.LEFT)
				.forEach(side -> rows.set(side.from(), side.to()));
			assertTrue(rows.cardinality() >= 126, cell + " texels: " + rows.cardinality());
		}
	}

	@Test
	void theColourComesFromALineWithoutGaps() {
		BitSet opaque = new BitSet();
		opaque.set(0, 32 * 32);
		for (int x = 0; x < 32; x += 2) {
			opaque.clear(x);
			opaque.clear(x + 32);
		}

		Side top = Outline.sides(List.of(new Outline(opaque, 32, 32)), 8).stream().filter(side -> side.edge() == Edge.TOP).findFirst().orElseThrow();
		assertEquals(side(Edge.TOP, 0, 0, 32, 2), top);
	}

	@Test
	void theColourNeverHasHoles() {
		Random random = new Random(4);
		for (int run = 0; run < 50; run++) {
			BitSet opaque = new BitSet();
			for (int i = 0; i < 64 * 64; i++) {
				opaque.set(i, random.nextInt(8) == 0);
			}

			for (Side side : Outline.sides(List.of(new Outline(opaque, 64, 64)), 4)) {
				assertTrue(side.colour().length() > 0);
				for (int along = side.colour().from(); along < side.colour().to(); along++) {
					int line = side.colour().line();
					assertTrue(opaque.get(side.edge().isHorizontal() ? along + line * 64 : line + along * 64));
				}
			}
		}
	}

	@Test
	void framesOfAnAnimationShareTheirSides() {
		BitSet left = new BitSet();
		BitSet both = new BitSet();
		for (int y = 0; y < 32; y++) {
			left.set(y * 32, y * 32 + 16);
			both.set(y * 32, y * 32 + 32);
		}

		Outline first = new Outline(left, 32, 32);
		Outline second = new Outline(both, 32, 32);
		assertEquals(4, Outline.sides(List.of(first, first), 8).size());
		assertEquals(7, Outline.sides(List.of(first, second), 8).size());
	}

	@Test
	void onlyWholeCellsLargerThanATexelAreUsed() {
		assertEquals(8, Outline.cellSize(128, 128, 16));
		assertEquals(2, Outline.cellSize(128, 128, 64));
		assertEquals(4, Outline.cellSize(64, 128, 32));
		assertEquals(0, Outline.cellSize(16, 16, 16));
		assertEquals(0, Outline.cellSize(100, 100, 16));
		assertEquals(0, Outline.cellSize(128, 20, 16));
	}

	private static Side side(final Edge edge, final int line, final int from, final int to, final int colourLine) {
		return new Side(edge, line, from, to, new Strip(colourLine, from, to));
	}
}
