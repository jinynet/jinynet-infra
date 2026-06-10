package cn.jinynet.sdk.amap.config;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.client.AmapClient;
import cn.jinynet.sdk.base.autoconfigure.SdkBaseAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * 高德地图服务自动配置
 * <p>
 * 通过 {@link Import} 引入 {@link SdkBaseAutoConfiguration}，
 * 确保 {@code @SdkLog} / {@code @SdkRetry} 切面已就绪。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(AmapProperties.class)
@Import(SdkBaseAutoConfiguration.class)
public class AmapAutoConfiguration {

    public static final String BEAN_NAME_OK_HTTP_CLIENT = "amapOkHttpClient";

    /**
     * 创建用于高德地图的 OkHttpClient
     */
    @Bean(BEAN_NAME_OK_HTTP_CLIENT)
    @ConditionalOnMissingBean(name = BEAN_NAME_OK_HTTP_CLIENT)
    public OkHttpClient okHttpClient(AmapProperties amapProperties) {
        log.debug("创建高德地图 OkHttpClient（connectTimeout={}ms, readTimeout={}ms）",
                amapProperties.getConnectTimeout(), amapProperties.getReadTimeout());
        return new OkHttpClient.Builder()
                .connectTimeout(amapProperties.getConnectTimeout(), amapProperties.getTimeoutUnit())
                .readTimeout(amapProperties.getReadTimeout(), amapProperties.getTimeoutUnit())
                .build();
    }

    /**
     * 创建高德 HTTP 执行器（由 AmapClient 与各 Api 实例共享）
     */
    @Bean
    @ConditionalOnMissingBean
    public AMapHttpExecutor amapHttpExecutor(AmapProperties amapProperties, OkHttpClient amapOkHttpClient) {
        log.debug("创建高德地图 AMapHttpExecutor");
        return new AMapHttpExecutor(amapProperties, amapOkHttpClient);
    }

    /**
     * 创建高德地图客户端（带重试/日志切面）
     */
    @Bean
    @ConditionalOnMissingBean
    public AmapClient amapClient(AMapHttpExecutor amapHttpExecutor) {
        log.debug("创建高德地图客户端（@SdkLog + @SdkRetry）");
        return new AmapClient(amapHttpExecutor);
    }
}
