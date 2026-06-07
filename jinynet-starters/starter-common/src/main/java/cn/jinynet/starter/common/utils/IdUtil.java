package cn.jinynet.starter.common.utils;

import java.util.UUID;

/**
 * ID生成工具类
 */
public class IdUtil {
    public static String fastSimpleUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
