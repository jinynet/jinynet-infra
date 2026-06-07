package cn.jinynet.starter.crypto.utils;

import org.jetbrains.annotations.NotNull;
import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt密码工具类
 *
 * @author jinty
 * @since 1.0
 */

public class BCryptUtils {

    /**
     * 生成盐
     *
     * @return 盐
     */
    public static String slat() {
        return BCrypt.gensalt(12);
    }

    /**
     * 加密明文密码（自动生成随机盐）
     *
     * @param plainPassword 用户输入的明文密码
     * @return 带盐的BCrypt哈希字符串
     */
    public static String encrypt(@NotNull String plainPassword) {
        String salt = slat();
        return BCrypt.hashpw(plainPassword, salt);
    }

    /**
     * 验证明文密码与存储的哈希密码是否匹配
     *
     * @param plainPassword  用户登录时输入的明文密码
     * @param hashedPassword 数据库中存储的哈希密码
     * @return 不匹配返回true，否则返回false
     */
    public static boolean isNotMatch(@NotNull String plainPassword, @NotNull String hashedPassword) {
        return !BCrypt.checkpw(plainPassword, hashedPassword);
    }
}