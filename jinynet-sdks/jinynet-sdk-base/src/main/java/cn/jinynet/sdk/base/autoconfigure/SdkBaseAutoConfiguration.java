package cn.jinynet.sdk.base.autoconfigure;

import cn.jinynet.sdk.base.aspect.SdkLogAspect;
import cn.jinynet.sdk.base.aspect.SdkRetryAspect;
import cn.jinynet.sdk.base.spi.SdkLogCollector;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * SDK 基础能力自动装配
 * <p>
 * <b>可自定义</b>：
 * <ol>
 *     <li>日志切面：通过向容器注册自定义 {@link SdkLogCollector}（或其子类 Bean，可替换默认空实现，接管 SDK 调用日志的结构化采集（落库 / 发 MQ 等）</li>
 *     <li>切面本身可直接注册自定义 {@link SdkLogAspect} / {@link SdkRetryAspect} Bean 以替换默认实现</li>
 * </ol>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
public class SdkBaseAutoConfiguration {

    /**
     * 默认日志采集器：空实现（不做任何事）。仅当容器中不存在任何其他 {@link SdkLogCollector} Bean 时才注册。
     * 业务方只需在自己的模块中注册一个自定义 Bean 即可接管采集逻辑（替换默认实现）。
     */
    @Bean
    @ConditionalOnMissingBean
    public SdkLogCollector defaultSdkLogCollector() {
        log.debug("注册默认 SDK 日志采集器：空实现（业务方未提供自定义 SdkLogCollector 时生效）");
        return SdkLogCollector.noop();
    }

    /**
     * 优先注入容器中已存在的 ObjectMapper；没有则创建一个默认实例。
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper sdkObjectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public SdkLogAspect sdkLogAspect(ObjectMapper sdkObjectMapper, SdkLogCollector sdkLogCollector) {
        log.debug("注册 SDK 日志切面：SdkLogAspect");
        return new SdkLogAspect(sdkObjectMapper, sdkLogCollector);
    }

    @Bean
    @ConditionalOnMissingBean
    public SdkRetryAspect sdkRetryAspect() {
        log.debug("注册 SDK 重试切面：SdkRetryAspect");
        return new SdkRetryAspect();
    }
}
