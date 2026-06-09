package cn.jinynet.sdk.amap.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.concurrent.TimeUnit;

/**
 * 高德地图配置
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = "amap")
public class AmapProperties {

    /**
     * 高德Web服务Key，必填
     */
    private String key;

    /**
     * 安全密钥，开启数字签名sig时必填
     */
    private String secret;

    /**
     * 高德地图api url
     */
    private String baseUrl = "https://restapi.amap.com";

    /**
     * 连接超时时间
     */
    private long connectTimeout = 5000;

    /**
     * 读取超时
     */
    private long readTimeout = 5000;

    /**
     * 默认超时单位
     */
    private TimeUnit timeoutUnit = TimeUnit.MILLISECONDS;
}
