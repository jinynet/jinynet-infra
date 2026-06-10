package cn.jinynet.sdk.amap.types;

import java.util.HashMap;
import java.util.Map;

/**
 * 请求参数接口
 *
 * @author jinty
 * @since 1.0
 */
public interface AmapRequest {

    /**
     * 转换为请求参数 Map
     *
     * @return 参数 Map
     */
    Map<String, String> toParamMap();

    /**
     * 将参数 Map 转换为查询字符串
     *
     * @return 查询字符串，格式：key1=value1&amp;key2=value2
     */
    default String toQueryString() {
        Map<String, String> params = toParamMap();
        if (params.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        params.forEach((key, value) -> {
            if (value != null && !value.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("&");
                }
                sb.append(key).append("=").append(value);
            }
        });
        return sb.toString();
    }

    /**
     * 将自身参数与另一个请求的参数合并
     *
     * @param other 另一个请求
     * @return 合并后的参数 Map
     */
    default Map<String, String> mergeWith(AmapRequest other) {
        Map<String, String> result = new HashMap<>(toParamMap());
        if (other != null) {
            result.putAll(other.toParamMap());
        }
        return result;
    }
}
