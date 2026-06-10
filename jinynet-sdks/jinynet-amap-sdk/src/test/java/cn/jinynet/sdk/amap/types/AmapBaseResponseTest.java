package cn.jinynet.sdk.amap.types;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AmapBaseResponse 单元测试
 */
class AmapBaseResponseTest {

    @Test
    void testSuccessResponse() {
        AmapBaseResponse response = new AmapBaseResponse();
        response.setStatus("1");
        response.setInfo("OK");
        response.setInfocode("10000");
        response.setCount("10");

        assertTrue(response.isSuccess());
        assertEquals("10000", response.getInfocode());
        assertEquals("10", response.getCount());
        assertNull(response.getErrorMsg());
        assertNull(response.getErrorDetail());
    }

    @Test
    void testFailedResponse() {
        AmapBaseResponse response = new AmapBaseResponse();
        response.setStatus("0");
        response.setInfo("INVALID_USER_KEY");
        response.setInfocode("10001");

        assertFalse(response.isSuccess());
        assertEquals("INVALID_USER_KEY", response.getErrorMsg());
        assertEquals("10001 - INVALID_USER_KEY", response.getErrorDetail());
    }

    @Test
    void testSuccessResponseWithNullInfo() {
        AmapBaseResponse response = new AmapBaseResponse();
        response.setStatus("1");

        assertTrue(response.isSuccess());
        assertNull(response.getErrorMsg());
        assertNull(response.getErrorDetail());
    }

    @Test
    void testFailedResponseWithNullInfocode() {
        AmapBaseResponse response = new AmapBaseResponse();
        response.setStatus("0");
        response.setInfo("ERROR");

        assertFalse(response.isSuccess());
        assertEquals("ERROR", response.getErrorMsg());
        assertEquals("null - ERROR", response.getErrorDetail());
    }

    @Test
    void testAllArgsConstructor() {
        AmapBaseResponse response = new AmapBaseResponse("1", "5", "OK", "10000");

        assertEquals("1", response.getStatus());
        assertEquals("5", response.getCount());
        assertEquals("OK", response.getInfo());
        assertEquals("10000", response.getInfocode());
        assertTrue(response.isSuccess());
    }
}
