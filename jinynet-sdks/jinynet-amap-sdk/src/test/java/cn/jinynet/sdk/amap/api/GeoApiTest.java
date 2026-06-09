package cn.jinynet.sdk.amap.api;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 地理编码接口测试
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
class GeoApiTest extends AmapApiTestBase {

    @Test
    void getGeo() {
        var request = new GeoApi.Request();
        request.setAddress("北京市朝阳区阜通东大街6号");
        request.setCity("北京");
        var geo = httpClient.geo.getGeo(request);
        assertTrue(geo.isSuccess());
        log.info(geo.getInfo());
    }
}