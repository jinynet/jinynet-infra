package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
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
    public Response getIpLocation(Request req) {
        return http.get(AmapApis.IP_LOCATION.getPath(), req, Response.class);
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
        /**
         * 省份名称
         * <p>
         * 若为直辖市则显示直辖市名称；
         * <p>
         * 如果在局域网 IP 网段内，则返回“局域网”；
         * <p>
         * 非法 IP 以及国外 IP 则返回空
         */
        private String province;
        /**
         * 城市名称
         * <p>
         * 若为直辖市则显示直辖市名称；
         * <p>
         * 如果为局域网网段内 IP 或者非法 IP 或国外 IP，则返回空
         */
        private Object city;

        /**
         * 城市的 adcode 编码
         * <p>
         * adcode 信息可参考 <a href="https://lbs.amap.com/api/webservice/download">城市编码表</a> 获取
         */
        private Object adcode;

        /**
         * 所在城市矩形区域范围
         * <p>
         * 所在城市范围的左下右上对标对
         */
        private Object rectangle;
    }
}
