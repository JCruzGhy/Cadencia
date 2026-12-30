package dev.cadencia.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class JobTest {
	@Test
	void lateJobsAreDiscardedWithoutWaitingForTheWorker() throws InterruptedException {
		CountDownLatch release = new CountDownLatch(1);
		try (Workers pool = new Workers(1)) {
			assertTrue(pool.offer(new FutureTask<>(() -> release.await(5, TimeUnit.SECONDS))));
			try (var job = pool.tryStart(1, Function.identity())) {
				assertNotNull(job);
				assertNull(job.takeReady());
				release.countDown();
				assertNull(job.takeReady());
			}
		} finally {
			release.countDown();
		}
	}

	@Test
	void onlySuccessfulJobsCanBeConsumedAndOnlyOnce() throws InterruptedException {
		try (Workers pool = new Workers(1);
			var success = pool.tryStart("data", Function.identity());
			var failed = pool.tryStart(0, n -> 1 / n)) {
			CountDownLatch reached = new CountDownLatch(1);
			assertTrue(pool.offer(new FutureTask<>(reached::countDown, null)));
			assertTrue(reached.await(3, TimeUnit.SECONDS));
			assertNotNull(success);
			assertNotNull(failed);
			assertEquals("data", success.takeReady());
			assertNull(success.takeReady());
			assertNull(failed.takeReady());
		}
	}
}
