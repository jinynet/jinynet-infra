package cn.jinynet.sdk.amap.client;

import cn.jinynet.sdk.amap.api.*;
import cn.jinynet.sdk.amap.config.AmapProperties;
import cn.jinynet.sdk.base.annotation.SdkLog;
import cn.jinynet.sdk.base.annotation.SdkRetry;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;

/**
 * 高德地图客户端（Spring Bean）
 * <p>
 * 所有公共便捷方法统一经过 {@code @SdkRetry}（自动重试）和 {@code @SdkLog}（调用日志）切面，
 * 通过 {@link AmapApis} 枚举向切面注入 provider / url / description 元信息。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@SdkLog(provider = "高德地图", sensitiveFields = {"key", "secret", "sig"})
@SdkRetry(maxAttempts = 3, backoffMs = 500, multiplier = 2.0, maxBackoffMs = 5000, retryOn = RuntimeException.class)
public class AmapClient {

    private final AMapHttpExecutor httpExecutor;

    public final StaticMapApi staticMap;
    public final IpLocationApi ipLocation;
    public final GeoApi geo;
    public final ReGepApi regeo;
    public final SearchPoi2Api searchPoi2;
    public final DirectionApi direction;
    public final DistrictApi district;
    public final TrafficApi traffic;
    public final CoordinateConvertApi coordinateConvert;
    public final InputtipsApi inputtips;
    public final WeatherApi weather;

    public AmapClient(AMapHttpExecutor httpExecutor) {
        this.httpExecutor = httpExecutor;
        this.staticMap = new StaticMapApi(httpExecutor);
        this.ipLocation = new IpLocationApi(httpExecutor);
        this.geo = new GeoApi(httpExecutor);
        this.regeo = new ReGepApi(httpExecutor);
        this.searchPoi2 = new SearchPoi2Api(httpExecutor);
        this.direction = new DirectionApi(httpExecutor);
        this.district = new DistrictApi(httpExecutor);
        this.traffic = new TrafficApi(httpExecutor);
        this.coordinateConvert = new CoordinateConvertApi(httpExecutor);
        this.inputtips = new InputtipsApi(httpExecutor);
        this.weather = new WeatherApi(httpExecutor);
    }

    @SdkLog(description = "地理编码接口")
    public GeoApi.Response geocode(String address, String city) {
        return httpExecutor.get(AmapApis.GEO, new GeoApi.Request(address, city, null, null), GeoApi.Response.class);
    }

    @SdkLog(description = "逆地理编码接口")
    public ReGepApi.Response regeoCode(String location) {
        ReGepApi.Request req = new ReGepApi.Request();
        req.setLocation(location);
        return httpExecutor.get(AmapApis.RE_GEO, req, ReGepApi.Response.class);
    }

    @SdkLog(description = "IP 定位接口")
    public IpLocationApi.Response ipLocate(String ip) {
        return httpExecutor.get(AmapApis.IP_LOCATION, new IpLocationApi.Request(ip), IpLocationApi.Response.class);
    }

    @SdkLog(description = "驾车路径规划接口")
    public DirectionApi.DrivingResponse driving(String origin, String destination, String strategy) {
        DirectionApi.DrivingRequest req = new DirectionApi.DrivingRequest();
        req.setOrigin(origin);
        req.setDestination(destination);
        req.setStrategy(strategy);
        return httpExecutor.get(AmapApis.DIRECTION_DRIVING, req, DirectionApi.DrivingResponse.class);
    }

    @SdkLog(description = "POI 关键字搜索接口")
    public SearchPoi2Api.TextSearchResponse poiSearch(String keywords, String region) {
        SearchPoi2Api.TextSearchRequest req = new SearchPoi2Api.TextSearchRequest();
        req.setKeywords(keywords);
        req.setRegion(region);
        return httpExecutor.get(AmapApis.POI_SEARCH2, req, SearchPoi2Api.TextSearchResponse.class);
    }

    @SdkLog(description = "天气查询接口")
    public WeatherApi.Response weather(String city, String extensions) {
        WeatherApi.Request req = new WeatherApi.Request();
        req.setCity(city);
        req.setExtensions(extensions);
        return httpExecutor.get(AmapApis.WEATHER, req, WeatherApi.Response.class);
    }

    @SdkLog(description = "行政区域查询接口")
    public DistrictApi.Response district(String keywords, String subdistrict) {
        DistrictApi.Request req = new DistrictApi.Request();
        req.setKeywords(keywords);
        req.setSubdistrict(subdistrict);
        return httpExecutor.get(AmapApis.DISTRICT, req, DistrictApi.Response.class);
    }

    @SdkLog(description = "坐标转换接口")
    public CoordinateConvertApi.Response convert(String locations, String coordsys) {
        CoordinateConvertApi.Request req = new CoordinateConvertApi.Request();
        req.setLocations(locations);
        req.setCoordsys(coordsys);
        return httpExecutor.get(AmapApis.COORDINATE_CONVERT, req, CoordinateConvertApi.Response.class);
    }

    @SdkLog(description = "输入提示接口")
    public InputtipsApi.Response inputtips(String keywords, String city) {
        InputtipsApi.Request req = new InputtipsApi.Request();
        req.setKeywords(keywords);
        req.setCity(city);
        return httpExecutor.get(AmapApis.INPUTTIPS, req, InputtipsApi.Response.class);
    }
}
