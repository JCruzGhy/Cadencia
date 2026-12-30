package dev.cadencia.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FramesTest {
	@Test
	void percentilesIgnoreTheTailOfThePreviousWindow() {
		long[] values = {1, 2, 3, 4, 99};
		assertEquals(2, Frames.percentile(values, 4, 50));
		assertEquals(4, Frames.percentile(values, 4, 99));
		assertEquals(1, Frames.percentile(values, 1, 95));
	}

	@Test
	void onlyFramesOverTheBudgetAreLate() {
		long[] values = {8_000_000, 8_333_333, 9_000_000, 17_000_000};
		assertEquals(500, Frames.late(values, 120));
		assertEquals(250, Frames.late(values, 60));
	}

	@Test
	void twoViewsKeepTheirSlotsAcrossExtractionAndDrawing() {
		Object first = new Object();
		Object second = new Object();
		Frames.begin();
		try {
			assertEquals(0, Frames.enter(first));
			assertEquals(1, Frames.enter(second));
			assertEquals(2, Frames.enter(first));
			assertEquals(1, Frames.enter(second));
			Frames.forget(second);
			assertEquals(0, Frames.enter(first));
		} finally {
			Frames.forget(first);
			Frames.end();
		}
	}
}
