package com.naga.distributedlockapp.lock;

public interface LockStrategy {
    boolean acquireLock(String resourceId, String ownerId);

    void releaseLock(String resourceId, String ownerId);
}
