package cn.jinynet.starter.crypto.autoconfigure;

import cn.jinynet.starter.crypto.handler.Base64CryptHandler;
import cn.jinynet.starter.crypto.handler.Sm4CryptHandler;
import cn.jinynet.starter.crypto.types.properties.CryptoProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Crypto自动配置
 *
 * @author jinty
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(CryptoProperties.class)
public class CryptoAutoConfiguration {

    /**
     * 配置 Base64CryptHandler
     *
     * @return Base64CryptHandler
     */
    @Bean
    @ConditionalOnMissingBean
    public Base64CryptHandler base64CryptHandler() {
        log.debug("配置 Base64CryptHandler" );
        return new Base64CryptHandler();
    }

    /**
     * 配置 Sm4CryptHandler
     *
     * @param config 配置
     * @return Sm4CryptHandler
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(name = "crypto.sm4.enabled", havingValue = "true")
    public Sm4CryptHandler sm4CryptHandler(CryptoProperties config) {
        log.debug("配置 Sm4CryptHandler" );
        return new Sm4CryptHandler(config.getSm4().getKey());
    }

    /**
     * 配置 PasswordEncoder
     *
     * @return PasswordEncoder
     */
    @Bean
    @ConditionalOnMissingBean
    public PasswordEncoder passwordEncoder() {
        log.debug("配置 PasswordEncoder" );
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}
