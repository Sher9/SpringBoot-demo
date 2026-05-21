package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * 异步服务 - 用于处理高并发请求
 */
@Service
public class AsyncService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncService.class);

    /**
     * 异步执行任务
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> executeAsync(Runnable task) {
        return CompletableFuture.runAsync(() -> {
            try {
                task.run();
            } catch (Exception e) {
                logger.error("Async task execution failed", e);
                throw e;
            }
        });
    }

    /**
     * 异步执行任务并返回结果
     */
    @Async("taskExecutor")
    public <T> CompletableFuture<T> executeAsyncWithResult(java.util.function.Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return supplier.get();
            } catch (Exception e) {
                logger.error("Async task with result execution failed", e);
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * IO密集型异步任务（用于数据库、文件操作）
     */
    @Async("ioTaskExecutor")
    public CompletableFuture<Void> executeIoTask(Runnable task) {
        return CompletableFuture.runAsync(task);
    }

    /**
     * 批量处理任务
     */
    @Async("compressTaskExecutor")
    public <T> CompletableFuture<Void> executeBatchTask(java.util.function.Consumer<T> consumer, T item) {
        return CompletableFuture.runAsync(() -> consumer.accept(item));
    }
}
