package cn.jinynet.sdk.amap.api;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * POI 搜索测试
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
class SearchPoi2ApiTest extends AmapApiTestBase {

    @Test
    void testTextSearch() {
        log.debug("开始测试关键字搜索");

        SearchPoi2Api.TextSearchRequest request = new SearchPoi2Api.TextSearchRequest();
        request.setKeywords("北京大学");
        request.setRegion("北京市");
        request.setPageSize(5);

        SearchPoi2Api.TextSearchResponse response = httpClient.searchPoi2.textSearch(request);

        log.info("搜索状态: status={}, info={}", response.getStatus(), response.getInfo());
        log.info("返回数量: {}", response.getCount());

        if (response.getPois() != null && !response.getPois().isEmpty()) {
            for (SearchPoi2Api.Poi poi : response.getPois()) {
                log.info("POI: name={}, address={}, location={}",
                    poi.getName(), poi.getAddress(), poi.getLocation());
            }
        }
    }

    @Test
    void testAroundSearch() {
        log.debug("开始测试周边搜索");

        SearchPoi2Api.AroundSearchRequest request = new SearchPoi2Api.AroundSearchRequest();
        request.setLocation("116.481485,39.990464");
        request.setKeywords("餐厅");
        request.setRadius(1000);
        request.setSortrule("distance");
        request.setPageSize(10);

        SearchPoi2Api.AroundSearchResponse response = httpClient.searchPoi2.aroundSearch(request);

        log.info("周边搜索返回数量: {}", response.getCount());
        if (response.getPois() != null) {
            response.getPois().forEach(poi ->
                log.info("  - {} (距离: {}米)", poi.getName(), poi.getDistance())
            );
        }
    }

    @Test
    void testIdSearch() {
        log.debug("开始测试ID搜索");

        SearchPoi2Api.IdSearchRequest request = new SearchPoi2Api.IdSearchRequest();
        request.setId("B000A7BD6C");
        request.setShowFields("business,tel,rating,cost");

        SearchPoi2Api.IdSearchResponse response = httpClient.searchPoi2.idSearch(request);

        if (response.getPois() != null && !response.getPois().isEmpty()) {
            SearchPoi2Api.Poi poi = response.getPois().get(0);
            log.info("POI详情: name={}, tel={}, rating={}, cost={}",
                poi.getName(), poi.getTel(), poi.getRating(), poi.getCost());
        }
    }
}
