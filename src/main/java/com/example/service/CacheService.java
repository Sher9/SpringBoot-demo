package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 缓存服务 - 用于高并发场景减少数据库压力
 */
@Service
public class CacheService {

    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);

    private static final String CACHE_PREFIX = "cache:";
    private static final long DEFAULT_TTL = 30 * 60; // 默认30分钟

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 设置缓存
     */
    public void set(String key, String value) {
        try {
            redisTemplate.opsForValue().set(CACHE_PREFIX + key, value, DEFAULT_TTL, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("Cache set error: key={}", key, e);
        }
    }

    /**
     * 设置缓存（自定义过期时间）
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(CACHE_PREFIX + key, value, timeout, unit);
        } catch (Exception e) {
            logger.error("Cache set error: key={}", key, e);
        }
    }

    /**
     * 获取缓存
     */
    public String get(String key) {
        try {
            return redisTemplate.opsForValue().get(CACHE_PREFIX + key);
        } catch (Exception e) {
            logger.error("Cache get error: key={}", key, e);
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(CACHE_PREFIX + key);
        } catch (Exception e) {
            logger.error("Cache delete error: key={}", key, e);
        }
    }

    /**
     * 删除多个缓存
     */
    public void delete(Collection<String> keys) {
        try {
            List<String> prefixedKeys = keys.stream().map(k -> CACHE_PREFIX + k).collect(Collectors.toList());
            redisTemplate.delete(prefixedKeys);
        } catch (Exception e) {
            logger.error("Cache delete error: keys={}", keys, e);
        }
    }

    /**
     * 缓存不存在时设置
     */
    public boolean setIfAbsent(String key, String value) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(CACHE_PREFIX + key, value, DEFAULT_TTL, TimeUnit.SECONDS);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Cache setIfAbsent error: key={}", key, e);
            return false;
        }
    }

    /**
     * 缓存不存在时设置（自定义过期时间）
     */
    public boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(CACHE_PREFIX + key, value, timeout, unit);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Cache setIfAbsent error: key={}", key, e);
            return false;
        }
    }

    /**
     * 分布式锁
     */
    public boolean lock(String key, long timeout, TimeUnit unit) {
        try {
            String lockKey = "lock:" + key;
            Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", timeout, unit);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Cache lock error: key={}", key, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     */
    public void unlock(String key) {
        try {
            redisTemplate.delete("lock:" + key);
        } catch (Exception e) {
            logger.error("Cache unlock error: key={}", key, e);
        }
    }

    /**
     * 获取缓存，如果不存在则从 supplier 获取并缓存
     */
    public String getOrLoad(String key, Supplier<String> loader) {
        String cached = get(key);
        if (cached != null) {
            return cached;
        }

        String value = loader.get();
        if (value != null) {
            set(key, value);
        }
        return value;
    }

    /**
     * 获取缓存，如果不存在则从 supplier 获取并缓存（自定义过期时间）
     */
    public String getOrLoad(String key, Supplier<String> loader, long timeout, TimeUnit unit) {
        String cached = get(key);
        if (cached != null) {
            return cached;
        }

        String value = loader.get();
        if (value != null) {
            set(key, value, timeout, unit);
        }
        return value;
    }

    /**
     * 计数器递增
     */
    public long increment(String key) {
        try {
            Long result = redisTemplate.opsForValue().increment(CACHE_PREFIX + key);
            return result != null ? result : 0;
        } catch (Exception e) {
            logger.error("Cache increment error: key={}", key, e);
            return 0;
        }
    }

    /**
     * 计数器递减
     */
    public long decrement(String key) {
        try {
            Long result = redisTemplate.opsForValue().decrement(CACHE_PREFIX + key);
            return result != null ? result : 0;
        } catch (Exception e) {
            logger.error("Cache decrement error: key={}", key, e);
            return 0;
        }
    }

    /**
     * 判断key是否存在
     */
    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(CACHE_PREFIX + key);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Cache exists error: key={}", key, e);
            return false;
        }
    }

    /**
     * 设置过期时间
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(CACHE_PREFIX + key, timeout, unit));
        } catch (Exception e) {
            logger.error("Cache expire error: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取hash类型的值
     */
    public Map<Object, Object> hGetAll(String key) {
        try {
            return redisTemplate.opsForHash().entries(CACHE_PREFIX + key);
        } catch (Exception e) {
            logger.error("Cache hGetAll error: key={}", key, e);
            return Collections.emptyMap();
        }
    }

    /**
     * 设置hash类型的值
     */
    public void hSet(String key, String hashKey, String value) {
        try {
            redisTemplate.opsForHash().put(CACHE_PREFIX + key, hashKey, value);
        } catch (Exception e) {
            logger.error("Cache hSet error: key={}, hashKey={}", key, hashKey, e);
        }
    }

    /**
     * 获取hash类型的单个值
     */
    public Object hGet(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().get(CACHE_PREFIX + key, hashKey);
        } catch (Exception e) {
            logger.error("Cache hGet error: key={}, hashKey={}", key, hashKey, e);
            return null;
        }
    }

    /**
     * 删除hash类型的值
     */
    public void hDel(String key, String... hashKeys) {
        try {
            redisTemplate.opsForHash().delete(CACHE_PREFIX + key, (Object[]) hashKeys);
        } catch (Exception e) {
            logger.error("Cache hDel error: key={}", key, e);
        }
    }
}
