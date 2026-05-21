package com.example.annotation;

import java.lang.annotation.*;

/**
 * 分布式锁注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {

    /**
     * 锁的key前缀
     */
    String keyPrefix() default "";

    /**
     * 锁的key参数索引（从0开始），默认使用第一个参数
     * 设置为-1表示使用所有参数组合
     */
    int keyIndex() default 0;

    /**
     * 等待时间（秒），0表示不等待
     */
    long waitTime() default 0;

    /**
     * 持有时间（秒），-1表示不自动释放（需手动释放）
     */
    long leaseTime() default 30;

    /**
     * 锁的key分隔符
     */
    String separator() default ":";
}
