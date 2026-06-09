package cn.jinynet.sdk.amap.utils;

/**
 * 位置构建器
 *
 * @author jinty
 * @since 1.0
 */
public class LocationBuilder {
    private final StringBuilder groupSb = new StringBuilder();

    /**
     * 添加单个点位坐标
     */
    public LocationBuilder point(double lng, double lat) {
        groupSb.append(lng).append(",").append(lat);
        return this;
    }

    public String build() {
        return groupSb.toString();
    }
}
