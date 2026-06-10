package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.base.spi.SdkApi;
import lombok.Getter;

/**
 * 高德地图开放接口枚举（实现 {@link SdkApi}，统一提供 provider/url/description 元信息）。
 *
 * @author jinty
 * @since 1.0
 */
@Getter
public enum AmapApis implements SdkApi {

    GEO("/v3/geocode/geo", "GET", "地理编码接口"),

    RE_GEO("/v3/geocode/regeo", "GET", "逆地理编码接口"),

    STATIC_MAP("/v3/staticmap", "GET", "静态地图接口"),

    IP_LOCATION("/v3/ip", "GET", "IP 定位接口"),

    POI_SEARCH2("/v5/place/text", "GET", "POI 关键字搜索 2.0"),

    POI_AROUND("/v5/place/around", "GET", "POI 周边搜索 2.0"),

    POI_POLYGON("/v5/place/polygon", "GET", "POI 多边形搜索 2.0"),

    POI_DETAIL("/v5/place/detail", "GET", "POI ID 详情 2.0"),

    DIRECTION_DRIVING("/v5/direction/driving", "GET", "驾车路径规划 2.0"),

    DIRECTION_WALKING("/v5/direction/walking", "GET", "步行路径规划 2.0"),

    DIRECTION_BICYCLING("/v5/direction/bicycling", "GET", "骑行路径规划 2.0"),

    DIRECTION_TRANSIT("/v5/direction/transit/integrated", "GET", "公交路径规划 2.0"),

    DISTRICT("/v3/config/district", "GET", "行政区域查询接口"),

    TRAFFIC_RECTANGLE("/v3/traffic/status/rectangle", "GET", "交通态势 - 矩形区域"),

    TRAFFIC_CIRCLE("/v3/traffic/status/circle", "GET", "交通态势 - 圆形区域"),

    TRAFFIC_ROAD("/v3/traffic/status/road", "GET", "交通态势 - 道路"),

    COORDINATE_CONVERT("/v3/assistant/coordinate/convert", "GET", "坐标转换接口"),

    INPUTTIPS("/v3/assistant/inputtips", "GET", "输入提示接口"),

    WEATHER("/v3/weather/weatherInfo", "GET", "天气查询接口"),

    ;

    private static final String PROVIDER = "高德地图";
    private static final String BASE_URL = "https://restapi.amap.com";

    private final String path;
    private final String method;
    private final String description;
    private final String url;

    AmapApis(String path, String method, String description) {
        this.path = path;
        this.method = method;
        this.description = description;
        this.url = BASE_URL + path;
    }

    @Override
    public String getProvider() {
        return PROVIDER;
    }
}

