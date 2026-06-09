package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.utils.LocationBuilder;
import cn.jinynet.sdk.amap.utils.MarkerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * 静态地图测试
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
class StaticMapApiTest extends AmapApiTestBase {

    /**
     * 获取静态地图（官方示例测试数据）
     */
    @Test
    void getStaticMap() {
        StaticMapApi.Request request = new StaticMapApi.Request();
        String location = new LocationBuilder()
                .point(116.481485, 39.990464)
                .build();
        request.setLocation(location);
        request.setZoom(10);
        request.setSize("750*300");
        String marker = new MarkerBuilder()
                .group("mid", "", "A")
                .point(location)
                .build();
        request.setMarkers(marker);
        var staticMap = httpClient.staticMap.getStaticMap(request);
        // 保存图片到本地
        try {
            java.nio.file.Files.write(java.nio.file.Paths.get("static-map.png"), staticMap);
        } catch (Exception e) {
            log.error("保存图片失败", e);
        }
    }
}