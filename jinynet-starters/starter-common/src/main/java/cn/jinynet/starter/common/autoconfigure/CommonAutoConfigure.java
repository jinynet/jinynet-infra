package cn.jinynet.starter.common.autoconfigure;

import cn.jinynet.starter.common.helper.SpringHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 通用自动配置类
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
public class CommonAutoConfigure {
    /**
     * 配置SpringHelper
     */
    @Bean
    @ConditionalOnMissingBean
    public SpringHelper springHelper() {
        log.debug("配置SpringHelper");
        return new SpringHelper();
    }
}
