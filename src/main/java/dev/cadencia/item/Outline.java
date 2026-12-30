package dev.cadencia.item;

import java.util.BitSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The sides of a flat item, taken from its texture in cells larger than a texel. All the measures are texels, from the top left. */
final class Outline {
	private final BitSet opaque;
	private final int width;
	private final int height;

	/** @param opaque texel {@code x + y * width} for each one that is drawn */
	Outline(final BitSet opaque, final int width, final int height) {
		this.opaque = opaque;
		this.width = width;
		this.height = height;
	}

	enum Edge {
		TOP(0, -1), BOTTOM(0, 1), LEFT(-1, 0), RIGHT(1, 0);

		private final int stepX;
		private final int stepY;

		Edge(final int stepX, final int stepY) {
			this.stepX = stepX;
			this.stepY = stepY;
		}

		boolean isHorizontal() {
			return this.stepX == 0;
		}

		/** Whether it is on the far side of its cell, to the right or below. */
		private boolean isFar() {
			return this.stepX + this.stepY > 0;
		}
	}

	/**
	 * @param line where it is: a row for a horizontal edge, a column for the others
	 * @param from where it starts along that line
	 * @param to where it ends, not included
	 * @param colour the texels that give it its colour
	 */
	record Side(Edge edge, int line, int from, int to, Strip colour) {
	}

	/** Part of a row or a column of texels, all of them drawn. */
	record Strip(int line, int from, int to) {
		int length() {
			return this.to - this.from;
		}
	}

	/** The texels in a cell when the longest side of a texture has that many, or 0 if they don't fit or are not larger than a texel. */
	static int cellSize(final int width, final int height, final int divisions) {
		int cell = Math.max(width, height) / divisions;
		return cell > 1 && cell * divisions == Math.max(width, height) && width % cell == 0 && height % cell == 0 ? cell : 0;
	}

	/** The same side in several frames of an animation comes once. */
	static List<Side> sides(final List<Outline> frames, final int cell) {
		Set<Side> sides = new LinkedHashSet<>();
		for (Outline frame : frames) {
			BitSet cells = frame.cells(cell);
			for (Edge edge : Edge.values()) {
				frame.addSides(sides, cells, edge, cell);
			}
		}

		return List.copyOf(sides);
	}

	/**
	 * Those with half of their texels drawn or more, so that an edge moves half a cell at most. And any with a part narrower than a cell,
	 * like the string of a bow, which would have no sides at all.
	 */
	private BitSet cells(final int cell) {
		int columns = this.width / cell;
		int[] drawn = new int[columns * (this.height / cell)];
		BitSet narrow = this.narrowerThan(cell);
		BitSet cells = new BitSet(drawn.length);
		for (int texel = this.opaque.nextSetBit(0); texel >= 0; texel = this.opaque.nextSetBit(texel + 1)) {
			int index = texel % this.width / cell + texel / this.width / cell * columns;
			drawn[index]++;
			if (drawn[index] * 2 >= cell * cell || narrow.get(texel)) {
				cells.set(index);
			}
		}

		return cells;
	}

	/** The texels drawn that no full square of that size covers. */
	private BitSet narrowerThan(final int size) {
		int[] sums = this.sums(this.opaque);
		BitSet squares = new BitSet(this.width * this.height);
		for (int y = 0; y + size <= this.height; y++) {
			for (int x = 0; x + size <= this.width; x++) {
				squares.set(x + y * this.width, this.sum(sums, x, y, x + size, y + size) == size * size);
			}
		}

		int[] squareSums = this.sums(squares);
		BitSet narrow = (BitSet)this.opaque.clone();
		for (int texel = narrow.nextSetBit(0); texel >= 0; texel = narrow.nextSetBit(texel + 1)) {
			int x = texel % this.width;
			int y = texel / this.width;
			if (this.sum(squareSums, Math.max(0, x - size + 1), Math.max(0, y - size + 1), x + 1, y + 1) > 0) {
				narrow.clear(texel);
			}
		}

		return narrow;
	}

	/** How many are set above and to the left of each corner between texels. */
	private int[] sums(final BitSet texels) {
		int[] sums = new int[(this.width + 1) * (this.height + 1)];
		for (int y = 0; y < this.height; y++) {
			int row = 0;
			for (int x = 0; x < this.width; x++) {
				row += texels.get(x + y * this.width) ? 1 : 0;
				sums[x + 1 + (y + 1) * (this.width + 1)] = sums[x + 1 + y * (this.width + 1)] + row;
			}
		}

		return sums;
	}

	private int sum(final int[] sums, final int fromX, final int fromY, final int toX, final int toY) {
		int row = this.width + 1;
		return sums[toX + toY * row] - sums[fromX + toY * row] - sums[toX + fromY * row] + sums[fromX + fromY * row];
	}

	private void addSides(final Set<Side> sides, final BitSet cells, final Edge edge, final int cell) {
		int columns = this.width / cell;
		int rows = this.height / cell;
		int lines = edge.isHorizontal() ? rows : columns;
		int length = edge.isHorizontal() ? columns : rows;
		for (int line = 0; line < lines; line++) {
			int start = -1;
			for (int along = 0; along <= length; along++) {
				int x = edge.isHorizontal() ? along : line;
				int y = edge.isHorizontal() ? line : along;
				boolean outside = along == length || !isSet(cells, x, y, columns, rows) || isSet(cells, x + edge.stepX, y + edge.stepY, columns, rows);
				if (outside && start >= 0) {
					sides.add(this.side(edge, line, start * cell, along * cell, cell));
					start = -1;
				} else if (!outside && start < 0) {
					start = along;
				}
			}
		}
	}

	private static boolean isSet(final BitSet cells, final int x, final int y, final int columns, final int rows) {
		return x >= 0 && y >= 0 && x < columns && y < rows && cells.get(x + y * columns);
	}

	/**
	 * Its colour comes from the longest strip without gaps, because what is transparent there would be a hole. The outermost of those, and
	 * two cells inwards at most.
	 */
	private Side side(final Edge edge, final int cellLine, final int from, final int to, final int cell) {
		int outermost = edge.isFar() ? (cellLine + 1) * cell - 1 : cellLine * cell;
		int inwards = edge.isFar() ? -1 : 1;
		int lines = edge.isHorizontal() ? this.height : this.width;
		Strip best = new Strip(outermost, from, from);
		for (int i = 0; i < cell * 2; i++) {
			int line = outermost + i * inwards;
			if (line < 0 || line >= lines) {
				break;
			}

			Strip strip = this.longestStrip(edge, line, from, to);
			if (strip.length() > best.length()) {
				best = strip;
			}
		}

		return new Side(edge, edge.isFar() ? outermost + 1 : outermost, from, to, best);
	}

	private Strip longestStrip(final Edge edge, final int line, final int from, final int to) {
		Strip longest = new Strip(line, from, from);
		int start = from;
		for (int along = from; along < to; along++) {
			if (!this.opaque.get(edge.isHorizontal() ? along + line * this.width : line + along * this.width)) {
				start = along + 1;
			} else if (along + 1 - start > longest.length()) {
				longest = new Strip(line, start, along + 1);
			}
		}

		return longest;
	}
}
