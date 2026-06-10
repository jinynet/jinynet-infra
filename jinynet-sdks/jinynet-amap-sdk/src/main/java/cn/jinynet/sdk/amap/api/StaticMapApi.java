package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.base.annotation.SdkLog;
import lombok.Data;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 高德静态地图
 *
 * @author jinty
 * @since 1.0
 */
public class StaticMapApi extends AbstractApi {
    public StaticMapApi(AMapHttpExecutor httpExecutor) {
        super(httpExecutor);
    }

    /**
     * 获取静态地图图片
     *
     * @param req 请求参数
     * @return 静态地图URL
     */
    @SdkLog(description = "静态地图接口")
    public byte[] getStaticMap(Request req) {
        return http.getBytes(AmapApis.STATIC_MAP, req);
    }

    /**
     * 高德地图静态地图 API 请求参数
     *
     * @author jinty
     * @since 1.0
     */
    @Data
    public static class Request implements AmapRequest {

        /**
         * 地图中心点
         * 中心点坐标，规则：经度和纬度用英文逗号分隔
         * 经纬度小数点后不得超过6位
         * 部分条件必填
         */
        private String location;

        /**
         * 地图级别
         * 地图缩放级别，取值范围 [1,17]
         * 必填
         */
        private int zoom = 10;

        /**
         * 地图大小
         * 图片宽度*图片高度，最大值为1024*1024
         * 可选，默认值：400*400
         */
        @Nullable
        private String size;

        /**
         * 普通/高清
         * 1：返回普通图
         * 2：调用高清图（宽高和zoom均加倍）
         * 可选，默认值：1
         */
        private int scale = 1;

        /**
         * 标注
         * 标注最大数量 10个
         * 可选
         */
        @Nullable
        private String markers;

        /**
         * 标签
         * 标签最大数量 10个
         * 可选
         */
        @Nullable
        private String labels;

        /**
         * 折线
         * 折线和多边形最大数量 4个
         * 可选
         */
        @Nullable
        private String paths;

        /**
         * 交通路况标识
         * 0：不展现
         * 1：展现
         * 可选，默认值：0
         */
        private Integer traffic = 0;

        @Override
        public Map<String, String> toParamMap() {
            var map = new HashMap<String, String>();
            map.put("location", location);
            map.put("zoom", String.valueOf(zoom));
            if (size != null) {
                map.put("size", size);
            }
            map.put("scale", String.valueOf(scale));
            if (markers != null) {
                map.put("markers", markers);
            }
            if (labels != null) {
                map.put("labels", labels);
            }
            if (paths != null) {
                map.put("paths", paths);
            }
            if (traffic != null) {
                map.put("traffic", String.valueOf(traffic));
            }
            return map;
        }
    }
}
