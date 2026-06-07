package cn.jinynet.starter.jimmer.autoconfigure;

import cn.jinynet.starter.jimmer.handler.JimmerExceptionHandler;
import cn.jinynet.starter.jimmer.interceptor.BaseEntityDraftInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Jimmer 基础设施自动配置类
 * <p>
 * 自动注册以下组件：
 * <ul>
 *   <li>{@link JimmerExceptionHandler} — Jimmer 异常全局处理器</li>
 *   <li>{@link BaseEntityDraftInterceptor} — 基础实体保存拦截器</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
public class JimmerAutoConfiguration {

    /**
     * 配置 Jimmer 异常处理器
     */
    @Bean
    @ConditionalOnMissingBean
    public JimmerExceptionHandler jimmerExceptionHandler() {
        log.debug("Jimmer 异常处理器");
        return new JimmerExceptionHandler();
    }

    /**
     * 配置基础实体 Draft 拦截器
     */
    @Bean
    @ConditionalOnMissingBean
    public BaseEntityDraftInterceptor baseEntityDraftInterceptor() {
        log.debug("基础实体 Draft 拦截器");
        return new BaseEntityDraftInterceptor();
    }
}
