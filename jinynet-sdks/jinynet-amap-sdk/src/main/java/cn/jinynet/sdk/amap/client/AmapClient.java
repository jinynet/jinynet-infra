package cn.jinynet.sdk.amap.client;

import cn.jinynet.sdk.amap.api.*;
import cn.jinynet.sdk.amap.config.AmapProperties;
import lombok.RequiredArgsConstructor;
import okhttp3.OkHttpClient;

/**
 * 高德地图客户端
 *
 * @author jinty
 * @since 1.0
 */
@RequiredArgsConstructor
public class AmapClient {
    private final AMapHttpExecutor httpExecutor;

    public final StaticMapApi staticMap;
    public final IpLocationApi ipLocation;
    public final GeoApi geo;
    public final ReGepApi reGep;
    public final ReGepApi regeo;
    public final SearchPoi2Api searchPoi2;

    public AmapClient(AmapProperties config, OkHttpClient okHttpClient) {
        this.httpExecutor = new AMapHttpExecutor(config, okHttpClient);

        // 初始化各个 Api
        this.staticMap = new StaticMapApi(httpExecutor);
        this.ipLocation = new IpLocationApi(httpExecutor);
        this.geo = new GeoApi(httpExecutor);
        this.reGep = new ReGepApi(httpExecutor);
        this.regeo = new ReGepApi(httpExecutor);
        this.searchPoi2 = new SearchPoi2Api(httpExecutor);


    }
}
