package cn.jinynet.starter.crypto.types.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".crypto")
public class CryptoProperties {

    /**
     * SM4配置
     */
    private Sm4 sm4 = new Sm4();


    @Data
    public static class Sm4 {
        /**
         * 是否启用
         */
        private boolean enabled = false;
        /**
         * 密钥
         */
        private String key;
    }
}
