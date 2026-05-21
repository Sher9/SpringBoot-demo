package com.example.aspect;

import com.example.annotation.AsyncExecute;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 异步执行切面
 */
@Aspect
@Component
public class AsyncExecuteAspect {

    private static final Logger logger = LoggerFactory.getLogger(AsyncExecuteAspect.class);

    @Autowired
    private org.springframework.context.ApplicationContext applicationContext;

    @Around("@annotation(com.example.annotation.AsyncExecute)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AsyncExecute asyncExecute = method.getAnnotation(AsyncExecute.class);

        String poolType = asyncExecute.pool();
        int timeout = asyncExecute.timeout();

        logger.info("AsyncExecuteAspect: method={}, pool={}, timeout={}s",
                    method.getName(), poolType, timeout);

        // 根据pool类型选择执行器
        Async asyncAnnotation = getAsyncAnnotation(poolType);
        if (asyncAnnotation == null) {
            logger.warn("AsyncExecuteAspect: Unknown pool type {}, executing synchronously", poolType);
            return joinPoint.proceed();
        }

        if (asyncExecute.waitResult()) {
            // 同步等待结果
            return executeAndWait(joinPoint, poolType, timeout);
        } else {
            // 异步执行，不等待结果
            executeAsync(joinPoint, poolType);
            return null;
        }
    }

    private Async getAsyncAnnotation(String poolType) {
        try {
            // 获取对应的Async bean
            String beanName = poolType + "TaskExecutor";
            Object executor = applicationContext.getBean(beanName);
            if (executor instanceof java.util.concurrent.Executor) {
                // 创建代理方法调用
                return new Async() {
                    @Override
                    public Class<? extends java.lang.annotation.Annotation> annotationType() {
                        return Async.class;
                    }

                    @Override
                    public String value() {
                        return beanName;
                    }
                };
            }
        } catch (Exception e) {
            logger.debug("AsyncExecuteAspect: Bean {} not found, using default", poolType);
        }

        // 返回默认的Async注解
        return new Async() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return Async.class;
            }

            @Override
            public String value() {
                return "taskExecutor";
            }
        };
    }

    private Object executeAndWait(ProceedingJoinPoint joinPoint, String poolType, int timeout) throws Throwable {
        String beanName = poolType + "TaskExecutor";
        try {
            java.util.concurrent.Executor executor = applicationContext.getBean(beanName, java.util.concurrent.Executor.class);
            CompletableFuture<Object> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return joinPoint.proceed();
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            }, executor);

            return future.get(timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("AsyncExecuteAspect: Execution failed or timeout, pool={}", poolType, e);
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    private void executeAsync(ProceedingJoinPoint joinPoint, String poolType) {
        String beanName = poolType + "TaskExecutor";
        try {
            java.util.concurrent.Executor executor = applicationContext.getBean(beanName, java.util.concurrent.Executor.class);
            CompletableFuture.runAsync(() -> {
                try {
                    joinPoint.proceed();
                } catch (Throwable e) {
                    logger.error("AsyncExecuteAspect: Async execution failed", e);
                }
            }, executor);
        } catch (Exception e) {
            logger.error("AsyncExecuteAspect: Failed to submit async task, pool={}", poolType, e);
        }
    }
}
