package com.naga.distributedlockapp.lock;

import com.naga.distributedlockapp.controller.TripAssignmentController;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedissonLockStrategy implements LockStrategy {
    private static final Logger logger = LoggerFactory.getLogger(RedissonLockStrategy.class.getName());

    private final String LOCK_PREFIX = "lock:driver:";
    private final RedissonClient redissonClient;
    private final int lockTtlSeconds;

    public RedissonLockStrategy(RedissonClient redissonClient, @Value("${lock.driver.ttl.seconds}") int lockTtlSeconds) {
        this.redissonClient = redissonClient;
        this.lockTtlSeconds = lockTtlSeconds;
    }

    @Override
    public boolean acquireLock(String resourceId, String ownerId) {
        logger.debug("acquireLock");
        String lockKey = LOCK_PREFIX + resourceId;
        RLock rLock = redissonClient.getLock(lockKey);
        try {
            return rLock.tryLock(0, lockTtlSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void releaseLock(String resourceId, String ownerId) {
        logger.debug("releaseLock");
        String lockKey = LOCK_PREFIX + resourceId;
        RLock lock = redissonClient.getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
