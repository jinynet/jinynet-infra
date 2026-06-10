package cn.jinynet.sdk.amap.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * 把 JSON 字符串或数组反序列化为 Java String。
 * <p>
 * 兼容场景：
 * <pre>
 * {"city":"北京市"}     → "北京市"
 * {"city":[]}          → null
 * {"city":["北京"]}    → "北京" (取首元素 toString)
 * {"city":null}        → null
 * </pre>
 * 用于高德 API 中某些字段"正常返回字符串 / 无数据返回空数组"的设计差异。
 *
 * @author jinty
 * @since 1.0
 */
public class StringOrArrayDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_STRING) {
            return p.getValueAsString();
        }
        if (token == JsonToken.START_ARRAY) {
            // 跳过整个数组；若需要取首元素可在此分支展开
            String first = null;
            while (p.nextToken() != JsonToken.END_ARRAY) {
                if (first == null && p.currentToken() == JsonToken.VALUE_STRING) {
                    first = p.getValueAsString();
                } else if (first == null && p.currentToken().isScalarValue()) {
                    first = p.getValueAsString();
                }
            }
            return first; // 空数组 → null；非空数组 → 首元素字符串
        }
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        // 数字等其他标量：返回 toString
        if (token.isScalarValue()) {
            return p.getValueAsString();
        }
        return null;
    }
}
