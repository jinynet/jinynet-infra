package cn.jinynet.sdk.amap.types;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AmapRequest 单元测试
 */
class AmapRequestTest {

    @Test
    void testToQueryString() {
        AmapRequest request = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key", "testKey");
                map.put("address", "北京市");
                map.put("output", "");
                return map;
            }
        };

        String queryString = request.toQueryString();

        assertTrue(queryString.contains("key=testKey"));
        assertTrue(queryString.contains("address=北京市"));
        assertFalse(queryString.contains("output="));
    }

    @Test
    void testToQueryStringEmpty() {
        AmapRequest request = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                return new HashMap<>();
            }
        };

        assertEquals("", request.toQueryString());
    }

    @Test
    void testMergeWith() {
        AmapRequest request1 = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key1", "value1");
                return map;
            }
        };

        AmapRequest request2 = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key2", "value2");
                return map;
            }
        };

        Map<String, String> merged = request1.mergeWith(request2);

        assertEquals("value1", merged.get("key1"));
        assertEquals("value2", merged.get("key2"));
    }

    @Test
    void testMergeWithNull() {
        AmapRequest request = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key", "value");
                return map;
            }
        };

        Map<String, String> merged = request.mergeWith(null);

        assertEquals("value", merged.get("key"));
    }

    @Test
    void testMergeWithOverride() {
        AmapRequest request1 = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key", "value1");
                return map;
            }
        };

        AmapRequest request2 = new AmapRequest() {
            @Override
            public Map<String, String> toParamMap() {
                Map<String, String> map = new HashMap<>();
                map.put("key", "value2");
                return map;
            }
        };

        Map<String, String> merged = request1.mergeWith(request2);

        assertEquals("value2", merged.get("key"));
    }
}
