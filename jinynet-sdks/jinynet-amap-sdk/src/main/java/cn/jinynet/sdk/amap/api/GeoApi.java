package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.base.annotation.SdkLog;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 地理编码接口
 *
 * @author jinty
 * @since 1.0
 */
public class GeoApi extends AbstractApi {
    public GeoApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 获取地理编码
     *
     * @param req 获取地理编码请求参数
     * @return 响应结果
     */
    @SdkLog(description = "地理编码接口")
    public Response getGeo(Request req) {
        return http.get(AmapApis.GEO, req, Response.class);
    }

    /**
     * 请求地理编码参数
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Request implements AmapRequest {
        /**
         * 结构化地址信息
         * <p>
         * 规则遵循：国家、省份、城市、区县、城镇、乡村、街道、门牌号码、屋邨、大厦，如：北京市朝阳区阜通东大街6号。
         * <p>
         * 必填
         */
        private String address;
        /**
         * 指定查询的城市
         * <p>
         * 可选输入内容包括：指定城市的中文（如北京）、指定城市的中文全拼（beijing）、citycode（010）、adcode（110000），不支持县级市。
         * 当指定城市查询内容为空时，会进行全国范围内的地址转换检索。 adcode 信息可参考 城市编码表 获取
         * <p>
         * 可选
         */
        private String city;

        /**
         * 返回数据格式
         * <p>
         * 可选输入内容包括：JSON，XML。设置 JSON 返回结果数据将会以 JSON 结构构成；如果设置 XML 返回结果数据将以 XML 结构构成。
         * <p>
         * 缺省值为 JSON
         */
        private String output = "JSON";

        /**
         * 回调函数
         * <p>
         * callback 值是用户定义的函数名称，此参数只在 output 参数设置为 JSON 时有效。
         * <p>
         * 可选
         */
        private String callback;


        @Override
        public Map<String, String> toParamMap() {
            String outputVal = output == null || output.isBlank() ? "JSON" : output;
            return Map.of(
                    "address", address == null ? "" : address,
                    "city", city == null ? "" : city,
                    "output", outputVal,
                    "callback", callback == null ? "" : callback
            );
        }
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Response extends AmapBaseResponse {
        /**
         * 地理编码信息列表
         */
        private List<Geocode> geocodes;
    }

    /**
     * 地理编码信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Geocode {
        /**
         * 格式化后的地址
         */
        @JsonProperty("formatted_address")
        private String formattedAddress;

        /**
         * 国家
         * <p>
         * 国内地址默认返回中国
         */
        private String country;

        /**
         * 地址所在的省份名
         * <p>
         * 例如：北京市。此处需要注意的是，中国的四大直辖市也算作省级单位。
         */
        private String province;

        /**
         * 地址所在的城市名
         * <p>
         * 例如：北京市
         */
        private String city;

        /**
         * 城市编码
         * <p>
         * 例如：010
         */
        private String citycode;

        /**
         * 地址所在的区
         * <p>
         * 例如：朝阳区
         */
        private String district;

        /**
         * 街道
         * <p>
         * 例如：阜通东大街
         */
        private String street;

        /**
         * 门牌
         * <p>
         * 例如：6号
         */
        private String number;

        /**
         * 区域编码
         * <p>
         * 例如：110101
         */
        private String adcode;

        /**
         * 坐标点
         * <p>
         * 格式：经度,纬度
         */
        private String location;

        /**
         * 匹配级别
         * <p>
         * 参见地理编码匹配级别列表
         */
        private String level;

        /**
         * 乡镇信息
         */
        private List<String> township;

        /**
         * 周边社区信息
         */
        private Neighborhood neighborhood;

        /**
         * 建筑信息
         */
        private Building building;
    }

    /**
     * 周边社区信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Neighborhood {
        /**
         * 社区名称
         */
        private List<String> name;

        /**
         * 社区类型
         */
        private List<String> type;
    }

    /**
     * 建筑信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Building {
        /**
         * 建筑名称
         */
        private List<String> name;

        /**
         * 建筑类型
         */
        private List<String> type;
    }

}
