package com.example.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.annotation.RateLimit;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 限流切面（基于Redis + Sa-Token用户标识）
 */
@Aspect
@Component
public class RateLimitAspect {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitAspect.class);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private HttpServletRequest request;

    @Around("@annotation(com.example.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        String key = generateKey(joinPoint);
        int limit = rateLimit.count();
        int timeout = rateLimit.time();

        try {
            Long currentCount = redisTemplate.opsForValue().increment(key);
            if (currentCount == null) {
                logger.warn("RateLimitAspect: Redis increment returned null, allowing request");
                return joinPoint.proceed();
            }

            if (currentCount == 1) {
                redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
            }

            if (currentCount > limit) {
                logger.warn("RateLimitAspect: Rate limit exceeded, key={}, count={}, limit={}", key, currentCount, limit);
                throw new RuntimeException(rateLimit.message());
            }

            logger.debug("RateLimitAspect: Request allowed, key={}, count={}, limit={}", key, currentCount, limit);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("RateLimitAspect: Redis operation failed, allowing request", e);
        }

        return joinPoint.proceed();
    }

    /**
     * 生成限流key：用户ID/匿名 + IP + 请求路径
     */
    private String generateKey(ProceedingJoinPoint joinPoint) {
        String userId = "anonymous";
        try {
            userId = String.valueOf(StpUtil.getLoginId());
        } catch (Exception e) {
            // 用户未登录
        }

        String ip = getClientIp();
        String uri = request.getRequestURI();
        return "rate_limit:" + userId + ":" + ip + ":" + uri;
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
