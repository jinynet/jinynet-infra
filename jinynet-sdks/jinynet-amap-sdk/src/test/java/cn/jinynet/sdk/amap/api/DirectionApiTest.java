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
 * DirectionApi 单元测试
 */
@ExtendWith(MockitoExtension.class)
class DirectionApiTest {

    @Mock
    private AMapHttpExecutor httpExecutor;

    private DirectionApi directionApi;

    @BeforeEach
    void setUp() {
        directionApi = new DirectionApi(httpExecutor);
    }

    @Test
    void testDrivingRequestParams() {
        DirectionApi.DrivingRequest request = new DirectionApi.DrivingRequest(
                "116.481028,39.989643",
                "116.465302,39.900431",
                null, null, null, "0", null, null, null, null, null, null, null
        );

        Map<String, String> params = request.toParamMap();

        assertEquals("116.481028,39.989643", params.get("origin"));
        assertEquals("116.465302,39.900431", params.get("destination"));
        assertEquals("0", params.get("strategy"));
    }

    @Test
    void testWalkingRequestParams() {
        DirectionApi.WalkingRequest request = new DirectionApi.WalkingRequest(
                "116.481028,39.989643",
                "116.465302,39.900431",
                null, null
        );

        Map<String, String> params = request.toParamMap();

        assertEquals("116.481028,39.989643", params.get("origin"));
        assertEquals("116.465302,39.900431", params.get("destination"));
    }

    @Test
    void testBicyclingRequestParams() {
        DirectionApi.BicyclingRequest request = new DirectionApi.BicyclingRequest(
                "116.481028,39.989643",
                "116.465302,39.900431",
                null, null
        );

        Map<String, String> params = request.toParamMap();

        assertEquals("116.481028,39.989643", params.get("origin"));
        assertEquals("116.465302,39.900431", params.get("destination"));
    }

    @Test
    void testTransitRequestParams() {
        DirectionApi.TransitRequest request = new DirectionApi.TransitRequest(
                "116.481028,39.989643",
                "116.465302,39.900431",
                "北京", null, "0", "1", "2024-03-19", "08:30", null, null
        );

        Map<String, String> params = request.toParamMap();

        assertEquals("116.481028,39.989643", params.get("origin"));
        assertEquals("116.465302,39.900431", params.get("destination"));
        assertEquals("北京", params.get("city"));
        assertEquals("0", params.get("strategy"));
        assertEquals("1", params.get("nightflag"));
        assertEquals("2024-03-19", params.get("date"));
        assertEquals("08:30", params.get("time"));
    }

    @Test
    void testDrivingRequestWithWaypoints() {
        DirectionApi.DrivingRequest request = new DirectionApi.DrivingRequest();
        request.setOrigin("116.481028,39.989643");
        request.setDestination("116.465302,39.900431");
        request.setWaypoints(1);

        Map<String, String> params = request.toParamMap();

        assertEquals("1", params.get("waypoints"));
    }

    @Test
    void testTransitRequestWithCityd() {
        DirectionApi.TransitRequest request = new DirectionApi.TransitRequest();
        request.setOrigin("116.481028,39.989643");
        request.setDestination("116.465302,39.900431");
        request.setCity("北京");
        request.setCityd("上海");

        Map<String, String> params = request.toParamMap();

        assertEquals("北京", params.get("city"));
        assertEquals("上海", params.get("cityd"));
    }
}
