package cn.jinynet.sdk.amap.api;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * ip定位测试
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
class IpLocationApiTest extends AmapApiTestBase {

    /**
     * 默认使用请求ip地址
     */
    @Test
    void getIpLocation() {
        IpLocationApi.Request request = new IpLocationApi.Request();
        var ipLocation = httpClient.ipLocation.getIpLocation(request);
        log.info(ipLocation.toString());
        // IpLocationApi.Response(province=四川省, city=成都市, adcode=510100, rectangle=103.9017713,30.53006918;104.2544496,30.79041003)
    }

    /**
     * 指定局域网ip地址
     */
    @Test
    void getIpLocationByIp() {
        IpLocationApi.Request request = new IpLocationApi.Request();
        request.setIp("192.168.3.11");
        var ipLocation = httpClient.ipLocation.getIpLocation(request);
        log.info(ipLocation.toString());
        // IpLocationApi.Response(province=局域网, city=[], adcode=[], rectangle=[])
    }
}