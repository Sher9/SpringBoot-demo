package com.example.common.util;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 用户工具类
 */
public class UserUtil {

    /**
     * 获取当前登录用户ID
     */
    public static Long getUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    /**
     * 获取当前登录用户名
     */
    public static String getUsername() {
        return StpUtil.getSession().getString("username");
    }

    /**
     * 判断是否已登录
     */
    public static boolean isLogin() {
        return StpUtil.isLogin();
    }

    /**
     * 获取Token
     */
    public static String getToken() {
        return StpUtil.getTokenValue();
    }
}
