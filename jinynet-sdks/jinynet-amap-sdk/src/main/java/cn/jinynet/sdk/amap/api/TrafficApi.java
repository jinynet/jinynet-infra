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
 * 交通态势查询接口
 *
 * @author jinty
 * @since 1.0
 */
public class TrafficApi extends AbstractApi {
    public TrafficApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 矩形区域交通态势
     */
    @SdkLog(description = "交通态势 - 矩形区域")
    public RectangleResponse rectangle(RectangleRequest req) {
        return http.get(AmapApis.TRAFFIC_RECTANGLE, req, RectangleResponse.class);
    }

    /**
     * 圆形区域交通态势
     */
    @SdkLog(description = "交通态势 - 圆形区域")
    public CircleResponse circle(CircleRequest req) {
        return http.get(AmapApis.TRAFFIC_CIRCLE, req, CircleResponse.class);
    }

    /**
     * 指定道路路况查询
     */
    @SdkLog(description = "交通态势 - 道路")
    public RoadResponse road(RoadRequest req) {
        return http.get(AmapApis.TRAFFIC_ROAD, req, RoadResponse.class);
    }

    // ==================== 矩形区域 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RectangleRequest implements AmapRequest {
        private String rectangle;
        private String level;
        private String extensions;
        private String callback;
        private String output;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("rectangle", rectangle);
            if (level != null) map.put("level", level);
            if (extensions != null) map.put("extensions", extensions);
            if (callback != null) map.put("callback", callback);
            if (output != null) map.put("output", output);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class RectangleResponse extends AmapBaseResponse {
        private TrafficEvaluation trafficinfo;
    }

    // ==================== 圆形区域 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CircleRequest implements AmapRequest {
        private String location;
        private String radius;
        private String level;
        private String extensions;
        private String callback;
        private String output;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("location", location);
            if (radius != null) map.put("radius", radius);
            if (level != null) map.put("level", level);
            if (extensions != null) map.put("extensions", extensions);
            if (callback != null) map.put("callback", callback);
            if (output != null) map.put("output", output);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class CircleResponse extends AmapBaseResponse {
        private TrafficEvaluation trafficinfo;
    }

    // ==================== 道路查询 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoadRequest implements AmapRequest {
        private String name;
        private String adcode;
        private String level;
        private String extensions;
        private String callback;
        private String output;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("name", name);
            if (adcode != null) map.put("adcode", adcode);
            if (level != null) map.put("level", level);
            if (extensions != null) map.put("extensions", extensions);
            if (callback != null) map.put("callback", callback);
            if (output != null) map.put("output", output);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class RoadResponse extends AmapBaseResponse {
        private TrafficEvaluation trafficinfo;
    }

    // ==================== 通用响应 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrafficEvaluation {
        private String evaluation;
        private List<RoadInfo> roads;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoadInfo {
        private String id;
        private String name;
        private String speed;
        private String direction;
        private String polyline;
        private String status;
    }
}
