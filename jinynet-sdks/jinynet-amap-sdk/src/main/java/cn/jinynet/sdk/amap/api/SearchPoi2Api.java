package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


import java.util.List;
import java.util.Map;

/**
 * POI 搜索 2.0 API
 * <p>
 * 提供多种场景的地点搜索能力：
 * <ul>
 *     <li>关键字搜索：通过文本关键字搜索地点</li>
 *     <li>周边搜索：设置圆心和半径搜索圆形区域内的地点</li>
 *     <li>多边形区域搜索：搜索坐标对应多边形内的地点</li>
 *     <li>ID 搜索：通过 POI ID 搜索地点信息</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
public class SearchPoi2Api extends AbstractApi {

    public SearchPoi2Api(AMapHttpExecutor http) {
        super(http);
    }

    /**
     * 关键字搜索
     *
     * @param req 请求参数
     * @return 搜索结果
     */
    public TextSearchResponse textSearch(TextSearchRequest req) {
        return http.get("/v5/place/text", req, TextSearchResponse.class);
    }

    /**
     * 周边搜索
     *
     * @param req 请求参数
     * @return 搜索结果
     */
    public AroundSearchResponse aroundSearch(AroundSearchRequest req) {
        return http.get("/v5/place/around", req, AroundSearchResponse.class);
    }

    /**
     * 多边形区域搜索
     *
     * @param req 请求参数
     * @return 搜索结果
     */
    public PolygonSearchResponse polygonSearch(PolygonSearchRequest req) {
        return http.get("/v5/place/polygon", req, PolygonSearchResponse.class);
    }

    /**
     * ID 搜索
     *
     * @param req 请求参数
     * @return 搜索结果
     */
    public IdSearchResponse idSearch(IdSearchRequest req) {
        return http.get("/v5/place/detail", req, IdSearchResponse.class);
    }

    // ==================== 关键字搜索 ====================

    /**
     * 关键字搜索请求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TextSearchRequest implements AmapRequest {
        /**
         * 高德 Key
         */
        private String key;

        /**
         * 地点关键字
         * <p>
         * 需要被检索的地点文本信息。只支持一个关键字，文本总长度不可超过80字符
         */
        private String keywords;

        /**
         * 指定地点类型
         * <p>
         * 可以传入多个 poi typecode，相互之间用"|"分隔
         */
        private String types;

        /**
         * 搜索区划
         * <p>
         * 可输入 citycode，adcode，cityname；cityname 仅支持城市级别和中文，如"北京市"
         */
        private String region;

        /**
         * 指定城市数据召回限制
         * <p>
         * 可选值：true/false
         * 为 true 时，仅召回 region 对应区域内数据
         */
        private Boolean cityLimit;

        /**
         * 返回结果控制
         * <p>
         * 用来筛选 response 结果中可选字段，多个字段间采用","进行分割
         * 未设置时，只返回基础信息类内字段
         */
        private String showFields;

        /**
         * 当前分页展示的数据条数
         * <p>
         * 取值范围：1-25
         */
        private Integer pageSize;

        /**
         * 请求第几分页
         */
        private Integer pageNum;

        /**
         * 数字签名
         */
        private String sig;

        /**
         * 返回结果格式类型
         * <p>
         * 默认格式为 json，目前只支持 json 格式
         */
        private String output;

        /**
         * 回调函数
         * <p>
         * 只在 output 参数设置为 JSON 时有效
         */
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new java.util.HashMap<>();
            map.put("key", key);
            map.put("keywords", keywords);
            map.put("types", types);
            map.put("region", region);
            if (cityLimit != null) {
                map.put("city_limit", String.valueOf(cityLimit));
            }
            map.put("show_fields", showFields);
            if (pageSize != null) {
                map.put("page_size", String.valueOf(pageSize));
            }
            if (pageNum != null) {
                map.put("page_num", String.valueOf(pageNum));
            }
            map.put("sig", sig);
            map.put("output", output);
            map.put("callback", callback);
            return map;
        }
    }

    /**
     * 关键字搜索响应
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class TextSearchResponse extends AmapBaseResponse {
        /**
         * 单次请求返回的实际 poi 点的个数
         */
        private String count;

        /**
         * 返回的 poi 完整集合
         */
        private List<Poi> pois;
    }

    // ==================== 周边搜索 ====================

    /**
     * 周边搜索请求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AroundSearchRequest implements AmapRequest {
        private String key;
        private String location;
        private String keywords;
        private String types;
        private Integer radius;
        private String filter;
        private String sortrule;
        private String showFields;
        private Integer pageSize;
        private Integer pageNum;
        private String sig;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new java.util.HashMap<>();
            map.put("key", key);
            map.put("location", location);
            map.put("keywords", keywords);
            map.put("types", types);
            if (radius != null) {
                map.put("radius", String.valueOf(radius));
            }
            map.put("filter", filter);
            map.put("sortrule", sortrule);
            map.put("show_fields", showFields);
            if (pageSize != null) {
                map.put("page_size", String.valueOf(pageSize));
            }
            if (pageNum != null) {
                map.put("page_num", String.valueOf(pageNum));
            }
            map.put("sig", sig);
            map.put("output", output);
            map.put("callback", callback);
            return map;
        }
    }

    /**
     * 周边搜索响应
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class AroundSearchResponse extends AmapBaseResponse {
        private String count;
        private List<Poi> pois;
    }

    // ==================== 多边形区域搜索 ====================

    /**
     * 多边形区域搜索请求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PolygonSearchRequest implements AmapRequest {
        private String key;
        private String polygon;
        private String keywords;
        private String types;
        private String showFields;
        private Integer pageSize;
        private Integer pageNum;
        private String sig;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new java.util.HashMap<>();
            map.put("key", key);
            map.put("polygon", polygon);
            map.put("keywords", keywords);
            map.put("types", types);
            map.put("show_fields", showFields);
            if (pageSize != null) {
                map.put("page_size", String.valueOf(pageSize));
            }
            if (pageNum != null) {
                map.put("page_num", String.valueOf(pageNum));
            }
            map.put("sig", sig);
            map.put("output", output);
            map.put("callback", callback);
            return map;
        }
    }

    /**
     * 多边形区域搜索响应
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class PolygonSearchResponse extends AmapBaseResponse {
        private String count;
        private List<Poi> pois;
    }

    // ==================== ID 搜索 ====================

    /**
     * ID 搜索请求
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdSearchRequest implements AmapRequest {
        private String key;
        private String id;
        private String showFields;
        private String sig;
        private String output;
        private String callback;

        @Override
        public Map<String, String> toParamMap() {
            Map<String, String> map = new java.util.HashMap<>();
            map.put("key", key);
            map.put("id", id);
            map.put("show_fields", showFields);
            map.put("sig", sig);
            map.put("output", output);
            map.put("callback", callback);
            return map;
        }
    }

    /**
     * ID 搜索响应
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class IdSearchResponse extends AmapBaseResponse {
        private String count;
        private List<Poi> pois;
    }

    // ==================== POI 对象 ====================

    /**
     * POI 信息对象
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Poi {
        /**
         * POI 名称
         */
        private String name;

        /**
         * POI 唯一标识
         */
        private String id;

        /**
         * 父 POI 的 ID
         */
        private String parent;

        /**
         * 离中心点距离，单位米（仅在周边搜索时有值）
         */
        private String distance;

        /**
         * POI 经纬度
         */
        private String location;

        /**
         * POI 所属类型
         */
        private String type;

        /**
         * POI 分类编码
         */
        private String typecode;

        /**
         * POI 所属省份
         */
        private String pname;

        /**
         * POI 所属城市
         */
        private String cityname;

        /**
         * POI 所属区县
         */
        private String adname;

        /**
         * POI 详细地址
         */
        private String address;

        /**
         * POI 所属省份编码
         */
        private String pcode;

        /**
         * POI 所属区域编码
         */
        private String adcode;

        /**
         * POI 所属城市编码
         */
        private String citycode;

        /**
         * 更新标志
         */
        private String updateflag;

        /**
         * 标签
         */
        private String atag;

        /**
         * 子 POI 信息（需通过 show_fields 设置）
         */
        private List<Children> children;

        /**
         * POI 商业信息（需通过 show_fields 设置）
         */
        private Business business;

        /**
         * POI 联系电话（需通过 show_fields 设置）
         */
        private String tel;

        /**
         * POI 特色内容（需通过 show_fields 设置）
         */
        private String tag;

        /**
         * POI 评分（需通过 show_fields 设置）
         */
        private String rating;

        /**
         * POI 人均消费（需通过 show_fields 设置）
         */
        private String cost;

        /**
         * 停车场类型（需通过 show_fields 设置）
         */
        private String parkingType;

        /**
         * POI 的别名（需通过 show_fields 设置）
         */
        private String alias;

        /**
         * POI 标识（需通过 show_fields 设置）
         */
        private String keytag;

        /**
         * 用于再次确认信息类型（需通过 show_fields 设置）
         */
        private String rectag;

        /**
         * 室内相关信息（需通过 show_fields 设置）
         */
        private Indoor indoor;

        /**
         * 导航位置相关信息（需通过 show_fields 设置）
         */
        private Navi navi;

        /**
         * 地理格 ID
         */
        private String gridcode;

        /**
         * POI 图片相关信息（需通过 show_fields 设置）
         */
        private List<Photo> photos;
    }

    /**
     * 子 POI 信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Children {
        /**
         * 子 POI 唯一标识
         */
        private String id;

        /**
         * 子 POI 名称
         */
        private String name;

        /**
         * 子 POI 经纬度
         */
        private String location;

        /**
         * 子 POI 详细地址
         */
        private String address;

        /**
         * 子 POI 所属类型
         */
        private String subtype;

        /**
         * 子 POI 分类编码
         */
        private String typecode;

        /**
         * 子 POI 分类信息
         */
        private String sname;
    }

    /**
     * POI 商业信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Business {
        /**
         * POI 所属商圈
         */
        private String businessArea;

        /**
         * POI 今日营业时间
         */
        private String opentimeToday;

        /**
         * POI 营业时间描述
         */
        private String opentimeWeek;

        /**
         * POI 标识（用于确认poi信息类型）
         */
        private String keytag;

        /**
         * POI 评分
         */
        private String rating;

        /**
         * POI 联系电话
         */
        private String tel;

        /**
         * 用于再次确认信息类型
         */
        private String rectag;
    }

    /**
     * 室内相关信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Indoor {
        /**
         * 是否有室内地图标志，1为有，0为没有
         */
        private String indoorMap;

        /**
         * 建筑物 POI ID
         */
        private String cpid;

        /**
         * 楼层索引
         */
        private String floor;

        /**
         * 所在楼层
         */
        private String truefloor;
    }

    /**
     * 导航位置相关信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Navi {
        /**
         * POI 对应的导航引导点坐标
         */
        private String naviPoiid;

        /**
         * POI 的入口经纬度坐标
         */
        private String entrLocation;

        /**
         * POI 的出口经纬度坐标
         */
        private String exitLocation;
    }

    /**
     * POI 图片信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Photo {
        /**
         * POI 的图片介绍
         */
        private String title;

        /**
         * POI 图片的下载链接
         */
        private String url;
    }
}
