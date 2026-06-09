package cn.jinynet.sdk.amap.api;

import lombok.Getter;

/**
 * 高度地图开放接口
 *
 * @author jinty
 * @since 1.0
 */
@Getter
public enum AmapApis {

    /**
     * <a href="https://lbs.amap.com/api/webservice/guide/api/georegeo#t4">地理编码</a>
     */
    GEO("/v3/geocode/geo", "GET"),

    /**
     * <a href="https://lbs.amap.com/api/webservice/guide/api/georegeo#t5">逆地理编码</a>
     */
    RE_GEO("/v3/geocode/regeo", "GET"),

    /**
     * <a href="https://lbs.amap.com/api/webservice/guide/api/staticmaps">静态地图</a>
     */
    STATIC_MAP("/v3/staticmap", "GET"),

    /**
     * <a href="https://lbs.amap.com/api/webservice/guide/api/ipconfig">ip定位</a>
     */
    IP_LOCATION("/v3/ip", "GET"),


    /**
     * <a href="https://lbs.amap.com/api/webservice/guide/api-advanced/newpoisearch">POI搜索2.0</a>
     */
    POI_SEARCH2("/v5/place/text", "GET"),

    ;
    /**
     * 请求路径
     */
    private final String path;

    /**
     * 请求方式
     */
    private final String method;

    AmapApis(String path, String method) {
        this.path = path;
        this.method = method;
    }
}
