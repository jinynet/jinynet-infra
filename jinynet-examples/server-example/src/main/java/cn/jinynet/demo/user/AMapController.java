package cn.jinynet.demo.user;

import cn.jinynet.sdk.amap.api.GeoApi;
import cn.jinynet.sdk.amap.api.IpLocationApi;
import cn.jinynet.sdk.amap.client.AmapClient;
import cn.jinynet.starter.common.types.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 高德地图
 *
 * @author jinty
 * @since 1.0
 */
@RestController
@RequestMapping("/amap")
@RequiredArgsConstructor
public class AMapController {

    private final AmapClient amapClient;

    /**
     * IP定位
     *
     * @param request  {@link IpLocationApi.Request} 请求参数，包含 ip 地址
     * @return 结果
     */
    @GetMapping("/ipLocation")
    public Result<IpLocationApi.Response> ipLocation(IpLocationApi.Request request) {
        return Result.success(amapClient.ipLocation.getIpLocation(request));
    }

    /**
     * 地理编码
     *
     * @param request 请求参数
     * @return 结果
     */
    @GetMapping("/geo")
    public Result<GeoApi.Response> geo(GeoApi.Request request) {
        return Result.success(amapClient.geo.getGeo(request));
    }

}
