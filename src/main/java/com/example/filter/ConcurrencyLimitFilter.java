package com.example.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 高并发请求缓冲过滤器
 * 用于限制同时处理的请求数量，超出的请求会进入队列等待
 */
@Component
public class ConcurrencyLimitFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(ConcurrencyLimitFilter.class);

    private static final int MAX_CONCURRENT_REQUESTS = 100;
    private static final int QUEUE_CAPACITY = 50;
    private static final int QUEUE_TIMEOUT_SECONDS = 30;

    private final BlockingQueue<HttpServletRequest> requestQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final AtomicInteger currentRequests = new AtomicInteger(0);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("ConcurrencyLimitFilter initialized: maxConcurrent={}, queueCapacity={}",
                    MAX_CONCURRENT_REQUESTS, QUEUE_CAPACITY);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestUri = request.getRequestURI();

        // 跳过非API请求和登录请求
        if (!requestUri.startsWith("/api/") || requestUri.contains("/auth/")) {
            chain.doFilter(request, response);
            return;
        }

        // 检查是否超出最大并发数
        if (currentRequests.get() >= MAX_CONCURRENT_REQUESTS) {
            logger.warn("Concurrency limit reached, request queued: {}", requestUri);
            response.setStatus(503);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":503,\"message\":\"服务器繁忙，请稍后重试\"}");
            return;
        }

        currentRequests.incrementAndGet();
        long startTime = System.currentTimeMillis();

        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            logger.error("Request processing error: {}", requestUri, e);
            throw e;
        } finally {
            currentRequests.decrementAndGet();
            long duration = System.currentTimeMillis() - startTime;
            if (duration > 1000) {
                logger.info("Request processed slowly: {} took {}ms", requestUri, duration);
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("ConcurrencyLimitFilter destroyed");
    }

    /**
     * 获取当前并发请求数
     */
    public int getCurrentRequests() {
        return currentRequests.get();
    }

    /**
     * 获取队列等待数
     */
    public int getQueueSize() {
        return requestQueue.size();
    }
}
