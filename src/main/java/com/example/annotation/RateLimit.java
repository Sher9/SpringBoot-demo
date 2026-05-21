package com.example.annotation;

import java.lang.annotation.*;

/**
 * 接口限流注解（基于Sa-Token实现）
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 时间窗口（秒）
     */
    int time() default 60;

    /**
     * 时间窗口内最大请求次数
     */
    int count() default 100;

    /**
     * 限流提示消息
     */
    String message() default "请求过于频繁，请稍后再试";
}
