package cn.jinynet.sdk.llm.config;

import cn.jinynet.sdk.base.autoconfigure.SdkBaseAutoConfiguration;
import cn.jinynet.sdk.llm.client.LlmClient;
import cn.jinynet.sdk.llm.client.LlmHttpExecutor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.concurrent.TimeUnit;

/**
 * 大语言模型服务自动配置
 * <p>
 * 通过 {@link Import} 引入 {@link SdkBaseAutoConfiguration}，
 * 确保 {@code @SdkLog} / {@code @SdkRetry} 切面已就绪。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(LlmProperties.class)
@Import(SdkBaseAutoConfiguration.class)
public class LlmAutoConfiguration {

    public static final String BEAN_NAME_OK_HTTP_CLIENT = "llmOkHttpClient";

    /**
     * 创建用于 LLM 的 OkHttpClient
     */
    @Bean(BEAN_NAME_OK_HTTP_CLIENT)
    @ConditionalOnMissingBean(name = BEAN_NAME_OK_HTTP_CLIENT)
    public OkHttpClient llmOkHttpClient(LlmProperties properties) {
        log.debug("创建 LLM OkHttpClient（connectTimeout={}ms, readTimeout={}ms）",
                properties.getConnectTimeout(), properties.getReadTimeout());
        return new OkHttpClient.Builder()
                .connectTimeout(properties.getConnectTimeout(), TimeUnit.MILLISECONDS)
                .readTimeout(properties.getReadTimeout(), TimeUnit.MILLISECONDS)
                .build();
    }

    /**
     * 创建 LLM HTTP 执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public LlmHttpExecutor llmHttpExecutor(LlmProperties properties,
                                           @org.springframework.beans.factory.annotation.Qualifier(BEAN_NAME_OK_HTTP_CLIENT) OkHttpClient llmOkHttpClient) {
        log.debug("创建 LlmHttpExecutor");
        return new LlmHttpExecutor(properties, llmOkHttpClient);
    }

    /**
     * 创建 LLM 客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public LlmClient llmClient(LlmHttpExecutor httpExecutor, LlmProperties properties) {
        log.debug("创建 LlmClient");
        return new LlmClient(httpExecutor, properties);
    }
}
