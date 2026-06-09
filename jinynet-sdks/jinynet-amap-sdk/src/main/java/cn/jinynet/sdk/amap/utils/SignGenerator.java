package cn.jinynet.sdk.amap.utils;

import java.util.Map;

/**
 * 签名生成器
 *
 * @author jinty
 * @since 1.0
 */
public class SignGenerator {
    /**
     * 生成签名
     *
     * @param params 参数
     * @param secret 密钥
     * @return 签名
     */
    public static String generate(Map<String, String> params, String secret) {
        // 1. 拼接有序参数：key1value1key2value2...
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String k = entry.getKey();
            String v = entry.getValue();
            if (v == null || v.isEmpty()) continue;
            sb.append(k).append(v);
        }
        // 2. 拼接密钥
        String plain = sb + secret;

        // 3. MD5 32位小写
        return md5(plain);
    }

    /**
     * MD5 32位小写
     *
     * @param str 待加密字符串
     * @return 加密结果
     */
    private static String md5(String str) {
        // 你自己的MD5工具，这里省略
        return null;
    }
}
