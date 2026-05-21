package com.example.aspect;

import com.example.entity.OperationLog;
import com.example.service.LogService;
import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private LogService logService;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("execution(* com.example.controller.*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取用户信息
        Long userId = null;
        String username = "anonymous";
        try {
            userId = StpUtil.getLoginIdAsLong();
            // 如果需要获取用户名，可以从数据库查询
        } catch (Exception e) {
            // 用户未登录
        }

        // 获取请求信息
        String requestUrl = request.getRequestURI();
        String requestMethod = request.getMethod();
        String userAgent = request.getHeader("User-Agent");
        String ip = getClientIp();

        // 获取参数
        String requestParams = getRequestParams(joinPoint);

        // 获取模块和操作类型
        String module = getModuleName(joinPoint);
        String operationType = getOperationType(requestMethod);

        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setModule(module);
        log.setOperationType(operationType);
        log.setDescription(operationType + " " + module);
        log.setRequestUrl(requestUrl);
        log.setRequestMethod(requestMethod);
        log.setRequestParams(requestParams);
        log.setOperationIp(ip);
        log.setUserAgent(userAgent);

        Object result = null;
        try {
            result = joinPoint.proceed();
            log.setStatus(1);
            log.setResponseResult(truncateResult(result));
            return result;
        } catch (Throwable e) {
            log.setStatus(0);
            log.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.setDuration(duration);
            log.setCreateTime(LocalDateTime.now());
            logService.saveOperationLog(log);
        }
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
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();

            if (paramNames == null || args == null) {
                return null;
            }

            StringBuilder params = new StringBuilder();
            for (int i = 0; i < paramNames.length; i++) {
                if (i > 0) {
                    params.append(", ");
                }
                Object arg = args[i];
                // 过滤敏感参数和大对象
                if (arg != null && isSimpleType(arg.getClass())) {
                    params.append(paramNames[i]).append("=").append(arg);
                } else {
                    params.append(paramNames[i]).append("=Object");
                }
            }
            return params.toString();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 判断是否为简单类型
     */
    private boolean isSimpleType(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz == String.class ||
                Number.class.isAssignableFrom(clazz) ||
                Boolean.class == clazz ||
                Character.class == clazz;
    }

    /**
     * 获取模块名称
     */
    private String getModuleName(ProceedingJoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        if (className.endsWith("Controller")) {
            return className.substring(0, className.length() - 10);
        }
        return className;
    }

    /**
     * 获取操作类型
     */
    private String getOperationType(String method) {
        switch (method.toUpperCase()) {
            case "POST":
                return "新增";
            case "PUT":
                return "修改";
            case "DELETE":
                return "删除";
            case "GET":
                return "查询";
            default:
                return "其他";
        }
    }

    /**
     * 截断结果（避免存储过大的数据）
     */
    private String truncateResult(Object result) {
        if (result == null) {
            return null;
        }
        try {
            String json = objectMapper.writeValueAsString(result);
            if (json.length() > 2000) {
                return json.substring(0, 2000) + "...(truncated)";
            }
            return json;
        } catch (Exception e) {
            return result.toString();
        }
    }
}
