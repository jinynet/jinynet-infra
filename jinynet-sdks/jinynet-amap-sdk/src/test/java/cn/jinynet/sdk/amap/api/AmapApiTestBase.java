package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AmapClient;
import cn.jinynet.sdk.amap.config.AmapProperties;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.BeforeEach;

/**
 * 高德地图 Api 测试基类
 *
 * @author jinty
 * @since 1.0
 */
public abstract class AmapApiTestBase {
    /**
     * 高德地图客户端
     */
    protected AmapClient httpClient;

    @BeforeEach
    void setUp() {
        String key = System.getenv("amap.key");
        if (key == null) {
            throw new RuntimeException("请设置环境变量 amap.key");
        }
        AmapProperties config = new AmapProperties();
        config.setKey(key);
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(config.getConnectTimeout(), config.getTimeoutUnit())
                .readTimeout(config.getReadTimeout(), config.getTimeoutUnit())
                .build();
        httpClient = new AmapClient(config, okHttpClient);
    }
}
