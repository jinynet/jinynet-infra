package cn.jinynet.sdk.amap.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LocationBuilder 单元测试
 */
class LocationBuilderTest {

    @Test
    void testSinglePoint() {
        String result = new LocationBuilder()
                .point(116.481028, 39.989643)
                .build();

        assertEquals("116.481028,39.989643", result);
    }

    @Test
    void testMultiplePoints() {
        String result = new LocationBuilder()
                .point(116.481028, 39.989643)
                .point(116.465302, 39.900431)
                .point(116.500244, 40.417801)
                .build();

        assertEquals("116.481028,39.989643;116.465302,39.900431;116.500244,40.417801", result);
    }

    @Test
    void testIntegerCoordinates() {
        String result = new LocationBuilder()
                .point(116.0, 39.0)
                .build();

        assertEquals("116,39", result);
    }

    @Test
    void testPointFromString() {
        String result = new LocationBuilder()
                .point("116.481028,39.989643")
                .build();

        assertEquals("116.481028,39.989643", result);
    }

    @Test
    void testClear() {
        LocationBuilder builder = new LocationBuilder()
                .point(116.481028, 39.989643)
                .point(116.465302, 39.900431);

        builder.clear();

        assertFalse(builder.hasPoint());
        assertEquals("", builder.build());
    }

    @Test
    void testHasPoint() {
        LocationBuilder emptyBuilder = new LocationBuilder();
        assertFalse(emptyBuilder.hasPoint());

        LocationBuilder builder = new LocationBuilder().point(116.481028, 39.989643);
        assertTrue(builder.hasPoint());
    }

    @Test
    void testInvalidLongitude() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LocationBuilder().point(181.0, 39.0);
        });
    }

    @Test
    void testInvalidLatitude() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LocationBuilder().point(116.0, 91.0);
        });
    }

    @Test
    void testEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LocationBuilder().point("");
        });
    }

    @Test
    void testInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LocationBuilder().point("116.481028");
        });
    }

    @Test
    void testPointsVarargs() {
        String result = new LocationBuilder()
                .points(
                        new double[]{116.481028, 39.989643},
                        new double[]{116.465302, 39.900431}
                )
                .build();

        assertEquals("116.481028,39.989643;116.465302,39.900431", result);
    }

    @Test
    void testPointsWithInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LocationBuilder().points(new double[]{116.481028});
        });
    }

    @Test
    void testBoundaryValues() {
        String min = new LocationBuilder()
                .point(-180, -90)
                .build();
        assertEquals("-180,-90", min);

        String max = new LocationBuilder()
                .point(180, 90)
                .build();
        assertEquals("180,90", max);
    }
}
