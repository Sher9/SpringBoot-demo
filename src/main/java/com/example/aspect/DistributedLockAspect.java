package com.example.aspect;

import com.example.annotation.DistributedLock;
import com.example.service.DistributedLockService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 分布式锁切面
 */
@Aspect
@Component
public class DistributedLockAspect {

    private static final Logger logger = LoggerFactory.getLogger(DistributedLockAspect.class);

    @Autowired
    private DistributedLockService distributedLockService;

    @Around("@annotation(com.example.annotation.DistributedLock)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DistributedLock lockAnnotation = method.getAnnotation(DistributedLock.class);

        String lockKey = generateLockKey(joinPoint, lockAnnotation);
        long waitTime = lockAnnotation.waitTime();
        long leaseTime = lockAnnotation.leaseTime();

        logger.debug("尝试获取分布式锁, key={}, waitTime={}, leaseTime={}", lockKey, waitTime, leaseTime);

        boolean acquired = distributedLockService.tryLock(lockKey, waitTime, leaseTime);

        if (!acquired) {
            logger.warn("获取分布式锁失败, key={}", lockKey);
            throw new RuntimeException("操作过于频繁，请稍后重试");
        }

        logger.debug("获取分布式锁成功, key={}", lockKey);

        try {
            return joinPoint.proceed();
        } finally {
            if (leaseTime > 0) {
                distributedLockService.unlock(lockKey);
                logger.debug("释放分布式锁, key={}", lockKey);
            }
        }
    }

    private String generateLockKey(ProceedingJoinPoint joinPoint, DistributedLock lockAnnotation) {
        String prefix = lockAnnotation.keyPrefix();
        String separator = lockAnnotation.separator();
        int keyIndex = lockAnnotation.keyIndex();

        Object[] args = joinPoint.getArgs();
        String keyValue;

        if (args == null || args.length == 0) {
            keyValue = "none";
        } else if (keyIndex >= 0 && keyIndex < args.length) {
            keyValue = String.valueOf(args[keyIndex]);
        } else if (keyIndex == -1) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(separator);
                }
                sb.append(args[i] != null ? args[i].toString() : "null");
            }
            keyValue = sb.toString();
        } else {
            keyValue = "none";
        }

        if (prefix.isEmpty()) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            prefix = method.getDeclaringClass().getSimpleName() + separator + method.getName();
        }

        return prefix + separator + keyValue;
    }
}
