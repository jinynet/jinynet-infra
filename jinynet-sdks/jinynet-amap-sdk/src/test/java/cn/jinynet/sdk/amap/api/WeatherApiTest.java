package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * WeatherApi 单元测试
 */
@ExtendWith(MockitoExtension.class)
class WeatherApiTest {

    @Mock
    private AMapHttpExecutor httpExecutor;

    private WeatherApi weatherApi;

    @BeforeEach
    void setUp() {
        weatherApi = new WeatherApi(httpExecutor);
    }

    @Test
    void testWeatherRequestParams() {
        WeatherApi.Request request = new WeatherApi.Request("110101", "all", null, null);

        Map<String, String> params = request.toParamMap();

        assertEquals("110101", params.get("city"));
        assertEquals("all", params.get("extensions"));
    }

    @Test
    void testWeatherRequestWithBaseExtensions() {
        WeatherApi.Request request = new WeatherApi.Request("北京", "base", null, null);

        Map<String, String> params = request.toParamMap();

        assertEquals("北京", params.get("city"));
        assertEquals("base", params.get("extensions"));
    }

    @Test
    void testWeatherRequestDefaultExtensions() {
        WeatherApi.Request request = new WeatherApi.Request();
        request.setCity("110101");

        Map<String, String> params = request.toParamMap();

        assertNull(params.get("extensions"));
    }

    @Test
    void testWeatherRequestWithOutput() {
        WeatherApi.Request request = new WeatherApi.Request("北京", "base", "JSON", "callbackFunc");

        Map<String, String> params = request.toParamMap();

        assertEquals("JSON", params.get("output"));
        assertEquals("callbackFunc", params.get("callback"));
    }
}
