package dev.cadencia.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Timeout(10)
class BatchTest {
	private static final Batch.Scope FRAME = new Batch.Scope(1, 23, "main");

	@Test
	void resultsStayInViewOrderEvenWhenTheSecondFinishesFirst() throws InterruptedException {
		try (Workers pool = new Workers(2); Batch<String, String> batch = new Batch<>(pool, FRAME)) {
			CountDownLatch release = new CountDownLatch(1);
			CountDownLatch started = new CountDownLatch(1);
			batch.submit(1, "first", value -> {
				started.countDown();
				await(release);
				return value;
			});
			assertTrue(started.await(3, TimeUnit.SECONDS));
			batch.submit(2, "second", value -> Thread.currentThread().getName().startsWith("Cadencia-") ? value : "wrong");
			// While the first worker is held, only the second can reach this barrier, after publishing its result.
			barrier(pool);
			release.countDown();
			List<Batch.Result<String>> results = batch.finish(FRAME, Function.identity());
			assertEquals(List.of("first", "second"), results.stream().map(Batch.Result::value).toList());
			assertEquals(List.of(1, 2), results.stream().map(Batch.Result::view).toList());
			assertTrue(results.getLast().background());
			assertTrue(batch.finish(FRAME, Function.identity()).isEmpty());
			assertThrows(IllegalStateException.class, () -> batch.submit(3, "late", Function.identity()));
		}
	}

	@Test
	void expiredFramesPassesAndWorldsNeverReachTheCaller() {
		try (Workers pool = new Workers(1)) {
			for (Batch.Scope stale : List.of(new Batch.Scope(2, 23, "main"), new Batch.Scope(1, 24, "main"), new Batch.Scope(1, 23, "shadow"))) {
				Batch<String, String> batch = new Batch<>(pool, FRAME);
				batch.submit(1, "old", Function.identity());
				assertTrue(batch.finish(stale, value -> fail("stale fallback")).isEmpty());
			}
		}
	}

	@Test
	void aFullQueueAndALateWorkerNeverHoldUpTheOwner() throws InterruptedException {
		try (Workers pool = new Workers(1); Batch<Integer, Integer> batch = new Batch<>(pool, FRAME)) {
			CountDownLatch started = new CountDownLatch(1);
			CountDownLatch interrupted = new CountDownLatch(1);
			CountDownLatch gate = new CountDownLatch(1);
			batch.submit(1, 0, value -> {
				started.countDown();
				try {
					gate.await();
				} catch (InterruptedException cancelled) {
					interrupted.countDown();
					Thread.currentThread().interrupt();
				}

				return value;
			});
			assertTrue(started.await(3, TimeUnit.SECONDS));
			AtomicBoolean ran = new AtomicBoolean();
			for (int i = 1; i < 10; i++) {
				batch.submit(2, i, value -> {
					ran.set(true);
					return value;
				});
			}

			assertFalse(ran.get());
			List<Batch.Result<Integer>> results = batch.finish(FRAME, value -> value * 10);
			assertEquals(10, results.size());
			assertEquals(new Batch.Result<>(1, 0, false), results.getFirst());
			assertEquals(new Batch.Result<>(2, 90, false), results.getLast());
			assertTrue(interrupted.await(3, TimeUnit.SECONDS));
			barrier(pool);
		}
	}

	@Test
	void failedComputationUsesTheOriginalPath() {
		try (Workers pool = new Workers(1); Batch<Integer, Integer> batch = new Batch<>(pool, FRAME)) {
			batch.submit(1, 14, value -> {
				throw new IllegalArgumentException("simulated failure");
			});
			barrier(pool);
			assertEquals(List.of(new Batch.Result<>(1, 28, false)), batch.finish(FRAME, value -> value * 2));
		}
	}

	@Test
	void onlyTheOwnerCanPublishAndClosingDiscardsPendingWork() throws Exception {
		try (Workers pool = new Workers(1); Batch<String, String> batch = new Batch<>(pool, FRAME)) {
			batch.submit(1, "first", Function.identity());
			FutureTask<Boolean> intruder = new FutureTask<>(() -> {
				assertThrows(IllegalStateException.class, () -> batch.finish(FRAME, Function.identity()));
				return true;
			});
			assertTrue(pool.offer(intruder));
			assertTrue(intruder.get(3, TimeUnit.SECONDS));
			pool.close();
			assertTrue(batch.finish(FRAME, Function.identity()).isEmpty());
			assertFalse(pool.offer(new FutureTask<>(() -> 3)));
		}
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 2, 4, 6})
	void workerCountDoesNotChangeTheAnswer(final int threads) {
		try (Workers pool = new Workers(threads)) {
			for (int frame = 0; frame < 250; frame++) {
				Batch.Scope scope = new Batch.Scope(3, frame, "profile");
				Batch<Integer, Integer> batch = new Batch<>(pool, scope);
				for (int view = 1; view <= 4; view++) {
					batch.submit(view, frame + view, value -> value * 3);
				}

				List<Batch.Result<Integer>> results = batch.finish(scope, value -> value * 3);
				assertEquals(4, results.size());
				for (Batch.Result<Integer> result : results) {
					assertEquals((frame + result.view()) * 3, result.value());
					if (threads == 0) {
						assertFalse(result.background());
					}
				}
			}
		}
	}

	private static void barrier(final Workers pool) {
		CountDownLatch reached = new CountDownLatch(1);
		assertTrue(pool.offer(new FutureTask<>(reached::countDown, null)));
		await(reached);
	}

	private static void await(final CountDownLatch latch) {
		try {
			assertTrue(latch.await(3, TimeUnit.SECONDS));
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
			fail(interrupted);
		}
	}
}
