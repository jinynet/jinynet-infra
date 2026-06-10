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
 * 天气查询接口
 *
 * @author jinty
 * @since 1.0
 */
public class WeatherApi extends AbstractApi {
    public WeatherApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 天气查询（实况/未来3天）
     */
    @SdkLog(description = "天气查询接口")
    public Response getWeather(Request req) {
        return http.get(AmapApis.WEATHER, req, Response.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request implements AmapRequest {
        private String city;
        private String extensions;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("city", city);
            if (extensions != null) map.put("extensions", extensions);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            return map;
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Response extends AmapBaseResponse {
        private String count;
        private List<LiveWeather> lives;
        private List<ForecastCast> forecasts;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LiveWeather {
        private String province;
        private String city;
        private String adcode;
        private String weather;
        private String temperature;
        private String winddirection;
        private String windpower;
        private String humidity;
        private String reporttime;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForecastCast {
        private String province;
        private String city;
        private String adcode;
        private String reporttime;
        private List<Cast> casts;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cast {
        private String date;
        private String week;
        private String dayweather;
        private String nightweather;
        private String daytemp;
        private String nighttemp;
        private String daywind;
        private String nightwind;
        private String daypower;
        private String nightpower;
    }
}
