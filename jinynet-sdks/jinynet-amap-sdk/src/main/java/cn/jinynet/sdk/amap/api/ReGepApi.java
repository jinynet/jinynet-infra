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
 * 逆地理编码接口
 *
 * @author jinty
 * @since 1.0
 */
public class ReGepApi extends AbstractApi {
    
    public ReGepApi(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 获取逆地理编码
     *
     * @param req 请求参数
     * @return 响应结果
     */
    @SdkLog(description = "逆地理编码接口")
    public Response getRegeo(Request req) {
        return http.get(AmapApis.RE_GEO, req, Response.class);
    }

    /**
     * 逆地理编码请求参数
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Request implements AmapRequest {
        
        /**
         * 经纬度坐标
         * <p>
         * 传入内容规则：经度在前，纬度在后，经纬度间以","分割，经纬度小数点后不要超过 6 位。
         * <p>
         * 必填
         */
        private String location;

        /**
         * 返回附近 POI 类型
         * <p>
         * 以下内容需要 extensions 参数为 all 时才生效。
         * 逆地理编码在进行坐标解析之后不仅可以返回地址描述，也可以返回经纬度附近符合限定要求的 POI 内容。
         * 设置 POI 类型参数相当于为上述操作限定要求。参数仅支持传入 POI TYPECODE，可以传入多个 POI TYPECODE，相互之间用"|"分隔。
         * <p>
         * 可选
         */
        private String poitype;

        /**
         * 搜索半径
         * <p>
         * radius 取值范围：0~3000，默认值：1000。单位：米
         * <p>
         * 可选，默认值：1000
         */
        private Integer radius;

        /**
         * 返回结果控制
         * <p>
         * extensions 参数默认取值是 base，也就是返回基本地址信息；
         * extensions 参数取值为 all 时会返回基本地址信息、附近 POI 内容、道路信息以及道路交叉口信息。
         * <p>
         * 可选，默认值：base
         */
        private String extensions;

        /**
         * 道路等级
         * <p>
         * 以下内容需要 extensions 参数为 all 时才生效。
         * 可选值：0，1
         * 当 roadlevel=0时，显示所有道路；
         * 当 roadlevel=1时，过滤非主干道路，仅输出主干道路数据。
         * <p>
         * 可选
         */
        private Integer roadlevel;

        /**
         * 数字签名
         * <p>
         * 请参考数字签名获取和使用方法
         * <p>
         * 可选
         */
        private String sig;

        /**
         * 返回数据格式类型
         * <p>
         * 可选输入内容包括：JSON，XML
         * <p>
         * 可选，默认值：JSON
         */
        private String output;

        /**
         * 回调函数
         * <p>
         * callback 值是用户定义的函数名称，此参数只在 output 参数设置为 JSON 时有效。
         * <p>
         * 可选
         */
        private String callback;

        /**
         * 是否优化 POI 返回顺序
         * <p>
         * 以下内容需要 extensions 参数为 all 时才生效。
         * homeorcorp 参数的设置可以影响召回 POI 内容的排序策略，目前提供三个可选参数：
         * 0：不对召回的排序策略进行干扰。
         * 1：综合大数据分析将居家相关的 POI 内容优先返回。
         * 2：综合大数据分析将公司相关的 POI 内容优先返回。
         * <p>
         * 可选，默认值：0
         */
        private Integer homeorcorp;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new HashMap<>();
            map.put("location", location);
            if (poitype != null) map.put("poitype", poitype);
            if (radius != null) map.put("radius", String.valueOf(radius));
            if (extensions != null) map.put("extensions", extensions);
            if (roadlevel != null) map.put("roadlevel", String.valueOf(roadlevel));
            if (sig != null) map.put("sig", sig);
            if (output != null) map.put("output", output);
            if (callback != null) map.put("callback", callback);
            if (homeorcorp != null) map.put("homeorcorp", String.valueOf(homeorcorp));
            return map;
        }
    }

    /**
     * 逆地理编码响应
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Response extends AmapBaseResponse {
        /**
         * 逆地理编码信息
         */
        private Regeocode regeocode;
    }

    /**
     * 逆地理编码数据
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Regeocode {
        /**
         * 地址信息
         */
        private AddressComponent addressComponent;

        /**
         * 格式化后的地址
         */
        private String formattedAddress;

        /**
         * 道路信息列表
         */
        private List<Road> roads;

        /**
         * 道路交叉口列表
         */
        private List<Roadintersection> roadinters;

        /**
         * POI 列表
         */
        private List<Poi> pois;

        /**
         * AOI 列表
         */
        private List<Aoi> aois;
    }

    /**
     * 地址组件信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressComponent {
        /**
         * 国家
         */
        private String country;

        /**
         * 省份
         */
        private String province;

        /**
         * 城市
         */
        private String city;

        /**
         * 城市编码
         */
        private String citycode;

        /**
         * 区县
         */
        private String district;

        /**
         * 区域编码
         */
        private String adcode;

        /**
         * 乡镇
         */
        private String township;

        /**
         * 乡镇编码
         */
        private String towncode;

        /**
         * 街道
         */
        private String street;

        /**
         * 门牌
         */
        private String number;

        /**
         * 商圈列表
         */
        private List<String> businessAreas;
    }

    /**
     * 道路信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Road {
        /**
         * 道路 ID
         */
        private String id;

        /**
         * 道路名称
         */
        private String name;

        /**
         * 道路方向
         */
        private String direction;

        /**
         * 道路距离（米）
         */
        private String distance;
    }

    /**
     * 道路交叉口信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Roadintersection {
        /**
         * 交叉口 ID
         */
        private String id;

        /**
         * 交叉口名称
         */
        private String name;

        /**
         * 交叉口坐标
         */
        private String location;

        /**
         * 交叉口方向
         */
        private String direction;

        /**
         * 交叉口距离（米）
         */
        private String distance;
    }

    /**
     * POI 信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Poi {
        /**
         * POI ID
         */
        private String id;

        /**
         * POI 名称
         */
        private String name;

        /**
         * POI 类型
         */
        private String type;

        /**
         * POI 类型编码
         */
        private String typecode;

        /**
         * POI 坐标
         */
        private String location;

        /**
         * POI 地址
         */
        private String address;

        /**
         * POI 距离（米）
         */
        private String distance;

        /**
         * POI 方向
         */
        private String direction;
    }

    /**
     * AOI 信息（兴趣面）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Aoi {
        /**
         * AOI ID
         */
        private String id;

        /**
         * AOI 名称
         */
        private String name;

        /**
         * AOI 坐标
         */
        private String location;

        /**
         * AOI 面积（平方米）
         */
        private String area;

        /**
         * AOI 距离（米）
         */
        private String distance;

        /**
         * AOI 方向
         */
        private String direction;
    }
}
