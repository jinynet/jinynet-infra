package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.amap.utils.StringOrArrayDeserializer;
import cn.jinynet.sdk.base.annotation.SdkLog;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 高德地图 IP 定位
 *
 * @author jinty
 * @since 1.0
 */
public class IpLocationApi extends AbstractApi {
    public IpLocationApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 获取 IP 定位
     *
     * @param req 请求参数
     * @return 响应结果
     */
    @SdkLog(description = "IP 定位接口")
    public Response getIpLocation(Request req) {
        return http.get(AmapApis.IP_LOCATION, req, Response.class);
    }

    /**
     * 高德地图 IP 定位 请求参数
     *
     * @author jinty
     * @since 1.0
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request implements AmapRequest {
        /**
         * ip 地址
         * 需要搜索的 IP 地址（仅支持国内）
         * 若用户不填写 IP，则取客户 http 之中的请求来进行定位
         * 可选，无缺省值
         */
        private String ip;

        @Override
        public Map<String, String> toParamMap() {
            if (ip == null) {
                return Map.of();
            }
            return Map.of(
                    "ip", ip
            );
        }
    }

    /**
     * 高德地图 IP 定位 响应结果
     *
     * @author jinty
     * @since 1.0
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Response extends AmapBaseResponse {

        @JsonDeserialize(using = StringOrArrayDeserializer.class)
        private String province;

        @JsonDeserialize(using = StringOrArrayDeserializer.class)
        private String city;

        @JsonDeserialize(using = StringOrArrayDeserializer.class)
        private String adcode;

        @JsonDeserialize(using = StringOrArrayDeserializer.class)
        private String rectangle;
    }
}
