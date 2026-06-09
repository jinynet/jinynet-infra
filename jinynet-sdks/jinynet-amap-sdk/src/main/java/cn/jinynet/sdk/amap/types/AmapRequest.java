package cn.jinynet.sdk.amap.types;

import java.util.Map;

/**
 * 请求参数
 *
 * @author jinty
 * @since 1.0
 */
public interface AmapRequest {
    Map<String, String> toParamMap();
}
