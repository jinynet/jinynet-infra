package cn.jinynet.sdk.amap.utils;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SignGenerator 单元测试
 */
class SignGeneratorTest {

    @Test
    void testGenerate() {
        Map<String, String> params = Map.of(
                "key", "testKey",
                "address", "北京市朝阳区阜通东大街6号",
                "city", "010"
        );
        String secret = "testSecret";

        String sign = SignGenerator.generate(params, secret);

        assertNotNull(sign);
        assertEquals(32, sign.length());
        assertTrue(sign.matches("[0-9a-f]{32}"));
    }

    @Test
    void testGenerateWithEmptyParams() {
        Map<String, String> params = Map.of();
        String secret = "testSecret";

        String sign = SignGenerator.generate(params, secret);

        assertNotNull(sign);
        assertEquals(32, sign.length());
    }

    @Test
    void testGenerateWithNullValues() {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("key", "testKey");
        params.put("address", null);
        params.put("city", "");
        String secret = "testSecret";

        String sign = SignGenerator.generate(params, secret);

        assertNotNull(sign);
        assertEquals(32, sign.length());
    }

    @Test
    void testGenerateConsistency() {
        Map<String, String> params = Map.of(
                "key", "testKey",
                "value", "testValue"
        );
        String secret = "testSecret";

        String sign1 = SignGenerator.generate(params, secret);
        String sign2 = SignGenerator.generate(params, secret);

        assertEquals(sign1, sign2, "相同输入应产生相同签名");
    }

    @Test
    void testGenerateDifferentParamsProduceDifferentSigns() {
        Map<String, String> params1 = Map.of("key", "value1");
        Map<String, String> params2 = Map.of("key", "value2");
        String secret = "testSecret";

        String sign1 = SignGenerator.generate(params1, secret);
        String sign2 = SignGenerator.generate(params2, secret);

        assertNotEquals(sign1, sign2, "不同参数应产生不同签名");
    }

    @Test
    void testGenerateDifferentSecretsProduceDifferentSigns() {
        Map<String, String> params = Map.of("key", "value");
        String secret1 = "secret1";
        String secret2 = "secret2";

        String sign1 = SignGenerator.generate(params, secret1);
        String sign2 = SignGenerator.generate(params, secret2);

        assertNotEquals(sign1, sign2, "不同密钥应产生不同签名");
    }
}
