package cn.jinynet.sdk.amap.utils;

/**
 * 位置构建器
 * <p>
 * 用于构建高德地图 API 中的坐标字符串
 *
 * @author jinty
 * @since 1.0
 */
public class LocationBuilder {
    private final StringBuilder sb = new StringBuilder();
    private boolean hasPoint = false;

    /**
     * 添加单个点位坐标
     *
     * @param lng 经度，范围 [-180, 180]
     * @param lat 纬度，范围 [-90, 90]
     * @return 构建器
     * @throws IllegalArgumentException 经纬度超出范围时抛出
     */
    public LocationBuilder point(double lng, double lat) {
        validate(lng, lat);
        if (hasPoint) {
            sb.append(";");
        }
        sb.append(format(lng)).append(",").append(format(lat));
        hasPoint = true;
        return this;
    }

    /**
     * 添加多个点位坐标
     *
     * @param points 坐标数组，格式：{{lng1, lat1}, {lng2, lat2}, ...}
     * @return 构建器
     */
    public LocationBuilder points(double[]... points) {
        for (double[] p : points) {
            if (p.length != 2) {
                throw new IllegalArgumentException("坐标点必须包含经度和纬度两个值");
            }
            point(p[0], p[1]);
        }
        return this;
    }

    /**
     * 添加坐标点（字符串格式）
     *
     * @param location 坐标字符串，格式：经度,纬度
     * @return 构建器
     */
    public LocationBuilder point(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("坐标字符串不能为空");
        }
        String[] parts = location.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("坐标格式不正确，应为：经度,纬度");
        }
        try {
            double lng = Double.parseDouble(parts[0].trim());
            double lat = Double.parseDouble(parts[1].trim());
            return point(lng, lat);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("坐标值必须是有效的数字", e);
        }
    }

    /**
     * 清除所有坐标
     *
     * @return 构建器
     */
    public LocationBuilder clear() {
        sb.setLength(0);
        hasPoint = false;
        return this;
    }

    /**
     * 构建坐标字符串
     *
     * @return 坐标字符串，格式：lng1,lat1;lng2,lat2
     */
    public String build() {
        return sb.toString();
    }

    /**
     * 判断是否有坐标
     *
     * @return 是否有坐标
     */
    public boolean hasPoint() {
        return hasPoint;
    }

    private void validate(double lng, double lat) {
        if (lng < -180 || lng > 180) {
            throw new IllegalArgumentException("经度超出范围 [-180, 180]：" + lng);
        }
        if (lat < -90 || lat > 90) {
            throw new IllegalArgumentException("纬度超出范围 [-90, 90]：" + lat);
        }
    }

    private String format(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
