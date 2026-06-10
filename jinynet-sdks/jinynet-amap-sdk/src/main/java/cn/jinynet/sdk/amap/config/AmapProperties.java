package cn.jinynet.sdk.amap.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.concurrent.TimeUnit;

/**
 * 高德地图配置
 * <p>
 * 通过 {@code amap.*} 前缀在 application.yml 中配置。
 * 示例：
 * <pre>
 * amap:
 *   key: your-amap-key            # 必填，高德开放平台申请
 *   secret: your-amap-secret      # 可选，开启签名验证时必填
 *   base-url: https://restapi.amap.com  # 可选，默认值
 *   connect-timeout: 5000         # 可选，连接超时（毫秒），默认 5000
 *   read-timeout: 5000            # 可选，读取超时（毫秒），默认 5000
 * </pre>
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = "amap")
public class AmapProperties {

    /**
     * 高德 Web 服务 Key，必填
     */
    private String key;

    /**
     * 安全密钥，开启数字签名 sig 时必填
     */
    private String secret;

    /**
     * 高德地图 API 基础 URL
     */
    private String baseUrl = "https://restapi.amap.com";

    /**
     * 连接超时时间
     */
    private long connectTimeout = 5000;

    /**
     * 读取超时时间
     */
    private long readTimeout = 5000;

    /**
     * 超时单位
     */
    private TimeUnit timeoutUnit = TimeUnit.MILLISECONDS;
}
