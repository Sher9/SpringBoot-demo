package com.example.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // 注册拦截器，路由规则写法（登录校验）
        registry.addInterceptor(new SaInterceptor(handler -> {
            SaRouter
                    // ===================== 白名单：直接放行 =====================
                    .match(
                            "/auth/login",
                            "/auth/captcha",
                            "/doc.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/webjars/**",
                            "/druid/**",
                            "/error"
                    ).stop() // 放行
                    // ===================== 剩余所有请求：必须登录 =====================
                    .match("/**")
                    .check(r -> StpUtil.checkLogin());

        })).addPathPatterns("/**");
    }
}