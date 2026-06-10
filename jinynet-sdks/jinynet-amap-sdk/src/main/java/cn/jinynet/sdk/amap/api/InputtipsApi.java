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
 * 输入提示接口
 *
 * @author jinty
 * @since 1.0
 */
public class InputtipsApi extends AbstractApi {
    public InputtipsApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 输入提示查询
     */
    @SdkLog(description = "输入提示接口")
    public Response getTips(Request req) {
        return http.get(AmapApis.INPUTTIPS, req, Response.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request implements AmapRequest {
        private String keywords;
        private String type;
        private String location;
        private String city;
        private String citylimit;
        private String datatype;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            if (keywords != null) map.put("keywords", keywords);
            if (type != null) map.put("type", type);
            if (location != null) map.put("location", location);
            if (city != null) map.put("city", city);
            if (citylimit != null) map.put("citylimit", citylimit);
            if (datatype != null) map.put("datatype", datatype);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Response extends AmapBaseResponse {
        private String count;
        private List<Tip> tips;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Tip {
        private String id;
        private String name;
        private String district;
        private String adcode;
        private String location;
        private String address;
        private String typecode;
    }
}
