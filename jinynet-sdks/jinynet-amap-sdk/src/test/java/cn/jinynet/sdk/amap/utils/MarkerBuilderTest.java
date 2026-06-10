package cn.jinynet.sdk.amap.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MarkerBuilder 单元测试
 */
class MarkerBuilderTest {

    @Test
    void testBasicGroup() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .point(116.481028, 39.989643)
                .point(116.465302, 39.900431)
                .build();

        assertEquals("mid,0xFF0000,1:116.481028,39.989643;116.465302,39.900431", result);
    }

    @Test
    void testMultipleGroups() {
        String result = new MarkerBuilder()
                .group("small", "0x00FF00", "A")
                .point(116.481028, 39.989643)
                .group("large", "0x0000FF", "B")
                .point(116.465302, 39.900431)
                .build();

        assertEquals("small,0x00FF00,A:116.481028,39.989643|large,0x0000FF,B:116.465302,39.900431", result);
    }

    @Test
    void testCustomGroup() {
        String result = new MarkerBuilder()
                .customGroup("https://example.com/icon.png")
                .point(116.481028, 39.989643)
                .build();

        assertEquals("-1,https://example.com/icon.png,0:116.481028,39.989643", result);
    }

    @Test
    void testWithAnchor() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1", "10,20")
                .point(116.481028, 39.989643)
                .build();

        assertEquals("mid,0xFF0000,1,10,20:116.481028,39.989643", result);
    }

    @Test
    void testOpacity() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .point(116.481028, 39.989643)
                .opacity(50)
                .build();

        assertEquals("mid,0xFF0000,1,50:116.481028,39.989643", result);
    }

    @Test
    void testInvalidOpacity() {
        assertThrows(IllegalArgumentException.class, () -> {
            new MarkerBuilder()
                    .group("mid", "0xFF0000", "1")
                    .point(116.481028, 39.989643)
                    .opacity(101);
        });
    }

    @Test
    void testPointsBatchAdd() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .points("116.481028,39.989643", "116.465302,39.900431", "116.500244,40.417801")
                .build();

        assertEquals("mid,0xFF0000,1:116.481028,39.989643;116.465302,39.900431;116.500244,40.417801", result);
    }

    @Test
    void testClear() {
        MarkerBuilder builder = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .point(116.481028, 39.989643);

        builder.clear();

        assertEquals("", builder.build());
    }

    @Test
    void testEmptyBuilder() {
        String result = new MarkerBuilder().build();
        assertEquals("", result);
    }

    @Test
    void testAutoCreateDefaultGroup() {
        String result = new MarkerBuilder()
                .point(116.481028, 39.989643)
                .build();

        assertTrue(result.contains("116.481028,39.989643"));
        assertTrue(result.contains(":"));
    }

    @Test
    void testGroupFlushOnNewGroup() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .point(116.481028, 39.989643)
                .group("mid", "0x00FF00", "2")
                .point(116.465302, 39.900431)
                .build();

        assertEquals("mid,0xFF0000,1:116.481028,39.989643|mid,0x00FF00,2:116.465302,39.900431", result);
    }

    @Test
    void testPointStringFormat() {
        String result = new MarkerBuilder()
                .group("mid", "0xFF0000", "1")
                .point("116.481028,39.989643")
                .build();

        assertEquals("mid,0xFF0000,1:116.481028,39.989643", result);
    }
}
