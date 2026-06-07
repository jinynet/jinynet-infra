package cn.jinynet.starter.log.utils;

import java.util.UUID;

public class TraceIdUtil {

    /**
     * 生成32位无分隔符的UUID作为链路TraceId
     *
     * @return java.lang.String 全局唯一的32位TraceId
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
