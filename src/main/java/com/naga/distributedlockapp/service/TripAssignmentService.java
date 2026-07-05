package com.naga.distributedlockapp.service;

import com.naga.distributedlockapp.lock.LockStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TripAssignmentService {

    private static final Logger logger = LoggerFactory.getLogger(TripAssignmentService.class);
    private final LockStrategy lockStrategy;

    public TripAssignmentService(LockStrategy lockStrategy) {
        this.lockStrategy = lockStrategy;
    }

    public boolean assignDriver(String driverId, String riderId, String tripId) {
        logger.debug("Attempting to assign driver : {} to rider : {} for trip : {}", driverId, riderId, tripId);
        boolean lockAcquired = lockStrategy.acquireLock(driverId, tripId);

        if (!lockAcquired) {
            logger.debug("Could not acquire lock for driver: {} already assigned", driverId);
            return false;
        }
        try {
            logger.debug("Lock acquired for driver: {}, assigning to rider: {}", driverId, riderId);
            return true;
        } finally {
            logger.debug("Lock released for driver: {}", driverId);
            lockStrategy.releaseLock(driverId, tripId);
        }
    }
}
