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
 * 路径规划2.0接口
 *
 * @author jinty
 * @since 1.0
 */
public class DirectionApi extends AbstractApi {
    public DirectionApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 驾车路径规划
     */
    @SdkLog(description = "驾车路径规划接口")
    public DrivingResponse driving(DrivingRequest req) {
        return http.get(AmapApis.DIRECTION_DRIVING, req, DrivingResponse.class);
    }

    /**
     * 步行路径规划
     */
    @SdkLog(description = "步行路径规划接口")
    public WalkingResponse walking(WalkingRequest req) {
        return http.get(AmapApis.DIRECTION_WALKING, req, WalkingResponse.class);
    }

    /**
     * 骑行路径规划
     */
    @SdkLog(description = "骑行路径规划接口")
    public BicyclingResponse bicycling(BicyclingRequest req) {
        return http.get(AmapApis.DIRECTION_BICYCLING, req, BicyclingResponse.class);
    }

    /**
     * 公交路径规划
     */
    @SdkLog(description = "公交路径规划接口")
    public TransitResponse transit(TransitRequest req) {
        return http.get(AmapApis.DIRECTION_TRANSIT, req, TransitResponse.class);
    }

    // ==================== 基础请求 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BaseRequest implements AmapRequest {
        protected String origin;
        protected String destination;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("origin", origin);
            map.put("destination", destination);
            return map;
        }
    }

    // ==================== 驾车 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrivingRequest implements AmapRequest {
        private String origin;
        private String destination;
        private String originId;
        private String destinationId;
        private String originType;
        private String strategy;
        private Integer waypoints;
        private String avoidpolygons;
        private String avoidRoad;
        private String avoidtype;
        private String nosteps;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("origin", origin);
            map.put("destination", destination);
            if (originId != null) map.put("originid", originId);
            if (destinationId != null) map.put("destinationid", destinationId);
            if (originType != null) map.put("origintype", originType);
            if (strategy != null) map.put("strategy", strategy);
            if (waypoints != null) map.put("waypoints", String.valueOf(waypoints));
            if (avoidpolygons != null) map.put("avoidpolygons", avoidpolygons);
            if (avoidRoad != null) map.put("avoidroad", avoidRoad);
            if (avoidtype != null) map.put("avoidtype", avoidtype);
            if (nosteps != null) map.put("nosteps", nosteps);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class DrivingResponse extends AmapBaseResponse {
        private String count;
        private Route route;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Route {
        private String origin;
        private String destination;
        private List<Path> paths;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Path {
        private String restriction;
        private String tolls;
        private String toll_road;
        private String distance;
        private String duration;
        private String polyline;
        private String navi;
        private List<Step> steps;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Step {
        private String instruction;
        private String orientation;
        private String road;
        private String distance;
        private String duration;
        private String polyline;
        private String action;
        private String assistant_action;
        private String township;
    }

    // ==================== 步行 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WalkingRequest implements AmapRequest {
        private String origin;
        private String destination;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("origin", origin);
            map.put("destination", destination);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class WalkingResponse extends AmapBaseResponse {
        private String count;
        private Route route;
    }

    // ==================== 骑行 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BicyclingRequest implements AmapRequest {
        private String origin;
        private String destination;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("origin", origin);
            map.put("destination", destination);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class BicyclingResponse extends AmapBaseResponse {
        private String count;
        private Route route;
    }

    // ==================== 公交 ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransitRequest implements AmapRequest {
        private String origin;
        private String destination;
        private String city;
        private String cityd;
        private String strategy;
        private String nightflag;
        private String date;
        private String time;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("origin", origin);
            map.put("destination", destination);
            if (city != null) map.put("city", city);
            if (cityd != null) map.put("cityd", cityd);
            if (strategy != null) map.put("strategy", strategy);
            if (nightflag != null) map.put("nightflag", nightflag);
            if (date != null) map.put("date", date);
            if (time != null) map.put("time", time);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class TransitResponse extends AmapBaseResponse {
        private String count;
        private Route route;
    }
}
