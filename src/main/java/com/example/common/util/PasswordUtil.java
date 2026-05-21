package com.example.common.util;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * 密码工具类
 */
public class PasswordUtil {

    /**
     * 加密密码
     */
    public static String encrypt(String password) {
        return DigestUtil.sha256Hex(password);
    }

    /**
     * 验证密码
     */
    public static boolean verify(String password, String encryptedPassword) {
        return encrypt(password).equals(encryptedPassword);
    }
}
