package com.example.service;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 分布式锁服务（基于Redisson）
 */
@Service
public class DistributedLockService {

    private static final Logger logger = LoggerFactory.getLogger(DistributedLockService.class);

    private static final String LOCK_PREFIX = "lock:";

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 获取分布式锁
     *
     * @param lockKey 锁key
     * @return 锁对象，未获取到返回null
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(LOCK_PREFIX + lockKey);
    }

    /**
     * 尝试获取锁（不等待）
     *
     * @param lockKey 锁key
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey) {
        return tryLock(lockKey, 0, -1);
    }

    /**
     * 尝试获取锁
     *
     * @param lockKey   锁key
     * @param waitTime  等待时间（秒），0表示不等待
     * @param leaseTime 持有时间（秒），-1表示不自动释放
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long waitTime, long leaseTime) {
        try {
            RLock lock = getLock(lockKey);
            boolean acquired;
            if (leaseTime > 0) {
                acquired = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            } else {
                acquired = lock.tryLock(waitTime, TimeUnit.SECONDS);
            }

            if (acquired) {
                logger.debug("获取分布式锁成功, lockKey={}", lockKey);
            } else {
                logger.warn("获取分布式锁失败, lockKey={}", lockKey);
            }
            return acquired;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("获取分布式锁被中断, lockKey={}", lockKey, e);
            return false;
        } catch (Exception e) {
            logger.error("获取分布式锁异常, lockKey={}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁key
     */
    public void unlock(String lockKey) {
        try {
            RLock lock = getLock(lockKey);
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
                logger.debug("释放分布式锁成功, lockKey={}", lockKey);
            }
        } catch (Exception e) {
            logger.error("释放分布式锁异常, lockKey={}", lockKey, e);
        }
    }

    /**
     * 释放锁
     *
     * @param lock RLock对象
     */
    public void unlock(RLock lock) {
        try {
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
                logger.debug("释放分布式锁成功");
            }
        } catch (Exception e) {
            logger.error("释放分布式锁异常", e);
        }
    }

    /**
     * 执行带锁的操作
     *
     * @param lockKey 锁key
     * @param action  操作
     * @param <T>     返回类型
     * @return 操作结果
     */
    public <T> T executeWithLock(String lockKey, java.util.function.Supplier<T> action) {
        return executeWithLock(lockKey, 0, -1, action);
    }

    /**
     * 执行带锁的操作
     *
     * @param lockKey   锁key
     * @param waitTime  等待时间（秒）
     * @param leaseTime 持有时间（秒）
     * @param action    操作
     * @param <T>      返回类型
     * @return 操作结果
     * @throws RuntimeException 如果无法获取锁
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, java.util.function.Supplier<T> action) {
        RLock lock = getLock(lockKey);
        boolean acquired = tryLock(lockKey, waitTime, leaseTime);

        if (!acquired) {
            throw new RuntimeException("无法获取锁，请稍后重试");
        }

        try {
            return action.get();
        } finally {
            unlock(lock);
        }
    }

    /**
     * 执行带锁的操作（无返回值）
     *
     * @param lockKey 锁key
     * @param action  操作
     * @throws RuntimeException 如果无法获取锁
     */
    public void executeWithLock(String lockKey, Runnable action) {
        executeWithLock(lockKey, 0, -1, () -> {
            action.run();
            return null;
        });
    }

    /**
     * 检查锁是否被持有
     *
     * @param lockKey 锁key
     * @return 是否被持有
     */
    public boolean isLocked(String lockKey) {
        try {
            RLock lock = getLock(lockKey);
            return lock != null && lock.isLocked();
        } catch (Exception e) {
            logger.error("检查锁状态异常, lockKey={}", lockKey, e);
            return false;
        }
    }
}
