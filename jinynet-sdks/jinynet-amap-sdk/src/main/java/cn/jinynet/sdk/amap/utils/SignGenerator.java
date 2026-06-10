package cn.jinynet.sdk.amap.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 签名生成器
 * <p>
 * 高德地图 API 签名算法：
 * 1. 将请求参数（包含 key 但排除 sig）按参数名 ASCII 升序排序
 * 2. 拼接成 key1value1key2value2... 格式
 * 3. 末尾拼接密钥
 * 4. 对拼接结果进行 MD5 32位小写加密
 *
 * @author jinty
 * @since 1.0
 * @see <a href="https://lbs.amap.com/api/webservice/guide/summary">高德签名机制</a>
 */
public class SignGenerator {
    /**
     * 生成签名
     * <p>
     * 高德签名规则：
     * 1. 将请求参数按参数名 ASCII 升序排序
     * 2. 排除 key 参数本身，只将其值参与签名
     * 3. 拼接成 key1value1key2value2... 格式
     * 4. 末尾拼接密钥 secret
     * 5. MD5 32位小写
     *
     * @param params 请求参数（已包含 key）
     * @param secret 密钥
     * @return 签名
     */
    public static String generate(Map<String, String> params, String secret) {
        if (params == null || params.isEmpty()) {
            return md5(secret);
        }

        // 1. 构建签名参数字符串（排除 sig，key 只参与排序但不参与拼接值）
        String signStr = params.entrySet().stream()
                // 排除 sig 参数
                .filter(e -> !"sig".equals(e.getKey()))
                // 按 ASCII 排序
                .sorted(Map.Entry.comparingByKey())
                // 拼接成 key1value1key2value2...
                .map(e -> e.getKey() + (e.getValue() != null ? e.getValue() : ""))
                .collect(Collectors.joining());

        // 2. 拼接密钥
        String plain = signStr + secret;

        // 3. MD5 32位小写
        return md5(plain);
    }

    /**
     * 生成签名（兼容旧接口）
     *
     * @param params 请求参数
     * @param secret 密钥
     * @return 签名
     */
    public static String sign(Map<String, String> params, String secret) {
        return generate(params, secret);
    }

    /**
     * MD5 32位小写
     *
     * @param str 待加密字符串
     * @return 加密结果
     */
    private static String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }
}
