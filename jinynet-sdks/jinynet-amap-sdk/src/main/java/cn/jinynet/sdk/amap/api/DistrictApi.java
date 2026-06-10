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
import java.util.List;
import java.util.Map;

/**
 * 行政区域查询接口
 *
 * @author jinty
 * @since 1.0
 */
public class DistrictApi extends AbstractApi {
    public DistrictApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 行政区域查询
     */
    @SdkLog(description = "行政区域查询接口")
    public Response getDistrict(Request req) {
        return http.get(AmapApis.DISTRICT, req, Response.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request implements AmapRequest {
        private String keywords;
        private String subdistrict;
        private String page;
        private String offset;
        private String extensions;
        private String filter;
        private String callback;
        private String output;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            if (keywords != null) map.put("keywords", keywords);
            if (subdistrict != null) map.put("subdistrict", subdistrict);
            if (page != null) map.put("page", page);
            if (offset != null) map.put("offset", offset);
            if (extensions != null) map.put("extensions", extensions);
            if (filter != null) map.put("filter", filter);
            if (callback != null) map.put("callback", callback);
            if (output != null) map.put("output", output);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Response extends AmapBaseResponse {
        private String count;
        private List<District> districts;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class District {
        private String citycode;
        private String adcode;
        private String name;
        private String polyline;
        private String center;
        private String level;
        private List<District> districts;
    }
}
