package cn.jinynet.sdk.amap.config;

import cn.jinynet.sdk.amap.client.AmapClient;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 高德地图服务自动配置
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(AmapProperties.class)
public class AmapAutoConfiguration {

    public static final String BEAN_NAME_OK_HTTP_CLIENT = "amapOkHttpClient";

    /**
     * 创建用于高德地图的 OkHttpClient
     *
     * @param amapProperties 高德地图配置
     * @return OkHttpClient
     */
    @Bean(name = BEAN_NAME_OK_HTTP_CLIENT)
    @ConditionalOnMissingBean(name = BEAN_NAME_OK_HTTP_CLIENT)
    public OkHttpClient okHttpClient(AmapProperties amapProperties) {
        log.debug("创建高德地图 OkHttpClient");
        return new OkHttpClient.Builder()
                .connectTimeout(amapProperties.getConnectTimeout(), amapProperties.getTimeoutUnit())
                .readTimeout(amapProperties.getReadTimeout(), amapProperties.getTimeoutUnit())
                .build();
    }

    /**
     * 创建用于高德地图的 HttpClient
     *
     * @param amapProperties   高德地图配置
     * @param amapOkHttpClient OkHttpClient
     * @return AmapClient 高德地图客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public AmapClient amapClient(AmapProperties amapProperties, OkHttpClient amapOkHttpClient) {
        log.debug("创建高德地图客户端");
        return new AmapClient(amapProperties, amapOkHttpClient);
    }
}
