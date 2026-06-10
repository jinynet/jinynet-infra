package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.base.annotation.SdkLog;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 坐标转换接口
 *
 * @author jinty
 * @since 1.0
 */
public class CoordinateConvertApi extends AbstractApi {
    public CoordinateConvertApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 坐标转换
     */
    @SdkLog(description = "坐标转换接口")
    public Response convert(Request req) {
        return http.get(AmapApis.COORDINATE_CONVERT, req, Response.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request implements AmapRequest {
        private String locations;
        private String coordsys;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("locations", locations);
            if (coordsys != null) map.put("coordsys", coordsys);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Response extends AmapBaseResponse {
        private String locations;
    }
}
