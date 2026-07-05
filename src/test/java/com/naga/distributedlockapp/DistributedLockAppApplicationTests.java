package com.naga.distributedlockapp;

import com.naga.distributedlockapp.service.TripAssignmentService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.concurrent.*;

@SpringBootTest
class DistributedLockAppApplicationTests {

	@Autowired
	public TripAssignmentService tripAssignmentService;

	@Test
	void contextLoads() {
		Assertions.assertNotNull(tripAssignmentService, "TripAssignmentService must not be null. " +
				"Ensure Redis is running via Docker: docker run --name redis-local -p 6379:6379 -d redis:7.2");
	}

	@Test
	void whenTwoThreadsAssignSameDriver_OnlyOneSucceeds() throws ExecutionException, InterruptedException {
		String driverId = "driverX";
		String riderAId = "riderA";
		String riderBId = "riderB";
		String tripAId = UUID.randomUUID().toString();
		String tripBId = UUID.randomUUID().toString();

		CountDownLatch countDownLatch = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(2);
		Future<Boolean> futureA = executor.submit(() -> {
			countDownLatch.await();
			return tripAssignmentService.assignDriver(driverId, riderAId, tripAId);
		});
		Future<Boolean> futureB = executor.submit(() -> {
			countDownLatch.await();
			return tripAssignmentService.assignDriver(driverId, riderBId, tripBId);
		});
		countDownLatch.countDown();

		boolean resultA = futureA.get();
		boolean resultB = futureB.get();

		Assertions.assertTrue(resultA || resultB, "Rider A assigned: " + resultA + " Rider B assigned: " + resultB);
		Assertions.assertFalse(resultA && resultB, "Double assignment detected!" + " Rider A assigned: " + resultA + " Rider B assigned: " + resultB);
		executor.shutdown();
		executor.awaitTermination(5, TimeUnit.SECONDS);
	}
}
