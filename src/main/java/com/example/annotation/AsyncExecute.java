package com.example.annotation;

import java.lang.annotation.*;

/**
 * 异步执行注解
 * 标注的方法将在异步线程池中执行
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AsyncExecute {

    /**
     * 线程池类型
     * - task: 通用任务线程池
     * - io: IO密集型任务线程池
     * - compress: 批量压缩任务线程池
     */
    String pool() default "task";

    /**
     * 是否等待结果
     */
    boolean waitResult() default false;

    /**
     * 超时时间（秒）
     */
    int timeout() default 60;
}
