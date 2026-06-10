package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.base.spi.SdkApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * GeoApi 单元测试（使用 Mockito 模拟 HTTP 执行器）
 */
@ExtendWith(MockitoExtension.class)
class GeoApiTest {

    @Mock
    private AMapHttpExecutor httpExecutor;

    private GeoApi geoApi;

    @BeforeEach
    void setUp() {
        geoApi = new GeoApi(httpExecutor);
    }

    @Test
    void testGetGeo() throws Exception {
        String jsonResponse = """
                {
                    "status": "1",
                    "info": "OK",
                    "infocode": "10000",
                    "count": "1",
                    "geocodes": [{
                        "formatted_address": "北京市朝阳区阜通东大街6号",
                        "province": "北京市",
                        "citycode": "010",
                        "city": "北京市",
                        "district": "朝阳区",
                        "adcode": "110105",
                        "location": "116.473028,39.993255",
                        "level": "门牌号"
                    }]
                }
                """;

        when(httpExecutor.get(eq(AmapApis.GEO), any(GeoApi.Request.class), eq(GeoApi.Response.class)))
                .thenAnswer(invocation -> {
                    ObjectMapper mapper = new ObjectMapper();
                    return mapper.readValue(jsonResponse, GeoApi.Response.class);
                });

        GeoApi.Request request = new GeoApi.Request("北京市朝阳区阜通东大街6号", "北京", null, null);
        GeoApi.Response response = geoApi.getGeo(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("10000", response.getInfocode());
        assertEquals("1", response.getCount());
        assertNotNull(response.getGeocodes());
        assertEquals(1, response.getGeocodes().size());

        GeoApi.Geocode geocode = response.getGeocodes().get(0);
        assertEquals("北京市朝阳区阜通东大街6号", geocode.getFormattedAddress());
        assertEquals("北京市", geocode.getProvince());
        assertEquals("110105", geocode.getAdcode());
        assertEquals("116.473028,39.993255", geocode.getLocation());
    }

    @Test
    void testGetGeoWithEmptyAddress() throws Exception {
        String jsonResponse = """
                {
                    "status": "0",
                    "info": "INVALID_USER_KEY",
                    "infocode": "10001",
                    "count": "0"
                }
                """;

        when(httpExecutor.get(any(SdkApi.class), any(GeoApi.Request.class), eq(GeoApi.Response.class)))
                .thenAnswer(invocation -> {
                    ObjectMapper mapper = new ObjectMapper();
                    return mapper.readValue(jsonResponse, GeoApi.Response.class);
                });

        GeoApi.Request request = new GeoApi.Request("", "", null, null);
        GeoApi.Response response = geoApi.getGeo(request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("10001", response.getInfocode());
    }

    @Test
    void testRequestToParamMap() {
        GeoApi.Request request = new GeoApi.Request("北京市朝阳区", "010", null, null);

        Map<String, String> params = request.toParamMap();

        assertEquals("北京市朝阳区", params.get("address"));
        assertEquals("010", params.get("city"));
        assertEquals("JSON", params.get("output"));
    }
}
