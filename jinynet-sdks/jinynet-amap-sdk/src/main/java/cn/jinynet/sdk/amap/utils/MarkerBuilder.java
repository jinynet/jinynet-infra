package cn.jinynet.sdk.amap.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 标注构建器
 * <p>
 * 格式: markersStyle1:location1;location2|markersStyle2:location3;location4
 * 其中：
 * - 冒号 : 分隔样式和坐标
 * - 分号 ; 分隔同一组内的多个坐标点
 * - 竖线 | 分隔不同的组
 *
 * @author jinty
 * @since 1.0
 */
public class MarkerBuilder {
    private final List<MarkerGroup> groups = new ArrayList<>();
    private MarkerGroup currentGroup;

    /**
     * 添加新的一组标注
     *
     * @param size  图标尺寸：small, mid, large
     * @param color 颜色：0x000000 ~ 0xffffff
     * @param label 标签：0-9, A-Z, 或单个中文字
     * @return 构建器
     */
    public MarkerBuilder group(String size, String color, String label) {
        if (currentGroup != null && !currentGroup.locations.isEmpty()) {
            groups.add(currentGroup);
        }
        currentGroup = new MarkerGroup(size, color, label);
        return this;
    }

    /**
     * 使用自定义图标添加一组标注
     *
     * @param imageUrl 自定义图标 URL（PNG 格式）
     * @return 构建器
     */
    public MarkerBuilder customGroup(String imageUrl) {
        if (currentGroup != null && !currentGroup.locations.isEmpty()) {
            groups.add(currentGroup);
        }
        currentGroup = new MarkerGroup(imageUrl);
        return this;
    }

    /**
     * 添加坐标点
     *
     * @param lng 经度
     * @param lat 纬度
     * @return 构建器
     */
    public MarkerBuilder point(double lng, double lat) {
        if (currentGroup == null) {
            throw new IllegalStateException("请先调用 group() 或 customGroup() 方法");
        }
        currentGroup.locations.add(lng + "," + lat);
        return this;
    }

    /**
     * 添加坐标点（字符串格式）
     *
     * @param location 坐标字符串，格式：经度,纬度
     * @return 构建器
     */
    public MarkerBuilder point(String location) {
        if (currentGroup == null) {
            throw new IllegalStateException("请先调用 group() 或 customGroup() 方法");
        }
        currentGroup.locations.add(location);
        return this;
    }

    /**
     * 生成最终 markers 参数字符串
     *
     * @return markers 参数值
     */
    public String build() {
        if (currentGroup != null && !currentGroup.locations.isEmpty()) {
            groups.add(currentGroup);
        }
        if (groups.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < groups.size(); i++) {
            MarkerGroup group = groups.get(i);
            sb.append(group.build());
            if (i < groups.size() - 1) {
                sb.append("|");
            }
        }
        return sb.toString();
    }

    /**
     * 标注组
     */
    private static class MarkerGroup {
        final String style;
        final List<String> locations = new ArrayList<>();

        MarkerGroup(String size, String color, String label) {
            this.style = size + "," + color + "," + label;
        }

        MarkerGroup(String imageUrl) {
            this.style = "-1," + imageUrl + ",0";
        }

        String build() {
            if (locations.isEmpty()) {
                return "";
            }
            return style + ":" + String.join(";", locations);
        }
    }
}
