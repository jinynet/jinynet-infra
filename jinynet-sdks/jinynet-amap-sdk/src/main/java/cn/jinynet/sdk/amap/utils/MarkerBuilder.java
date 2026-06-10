package cn.jinynet.sdk.amap.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 标注构建器
 * <p>
 * 用于构建高德静态地图 API 中的 markers 参数
 * <p>
 * 格式: markersStyle1:location1;location2|markersStyle2:location3;location4
 * <p>
 * 其中：
 * <ul>
 *   <li>冒号 : 分隔样式和坐标</li>
 *   <li>分号 ; 分隔同一组内的多个坐标点</li>
 *   <li>竖线 | 分隔不同的组</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 * @see <a href="https://lbs.amap.com/api/webservice/guide/api/staticmaps">静态地图 API</a>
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
        flushCurrentGroup();
        currentGroup = new MarkerGroup(size, color, label);
        return this;
    }

    /**
     * 添加带锚点偏移的标注组
     *
     * @param size    图标尺寸：small, mid, large
     * @param color   颜色：0x000000 ~ 0xffffff
     * @param label   标签：0-9, A-Z, 或单个中文字
     * @param anchor  锚点偏移，格式：x,y
     * @return 构建器
     */
    public MarkerBuilder group(String size, String color, String label, String anchor) {
        flushCurrentGroup();
        currentGroup = new MarkerGroup(size, color, label, anchor);
        return this;
    }

    /**
     * 使用自定义图标添加一组标注
     *
     * @param imageUrl 自定义图标 URL（PNG 格式）
     * @return 构建器
     */
    public MarkerBuilder customGroup(String imageUrl) {
        flushCurrentGroup();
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
        ensureGroup();
        currentGroup.addPoint(lng + "," + lat);
        return this;
    }

    /**
     * 添加坐标点（字符串格式）
     *
     * @param location 坐标字符串，格式：经度,纬度
     * @return 构建器
     */
    public MarkerBuilder point(String location) {
        ensureGroup();
        currentGroup.addPoint(location);
        return this;
    }

    /**
     * 批量添加坐标点
     *
     * @param locations 坐标字符串数组
     * @return 构建器
     */
    public MarkerBuilder points(String... locations) {
        ensureGroup();
        for (String loc : locations) {
            currentGroup.addPoint(loc);
        }
        return this;
    }

    /**
     * 设置标注图标透明度
     *
     * @param opacity 透明度，范围 0-100
     * @return 构建器
     */
    public MarkerBuilder opacity(int opacity) {
        ensureGroup();
        currentGroup.setOpacity(opacity);
        return this;
    }

    /**
     * 清除所有标注
     *
     * @return 构建器
     */
    public MarkerBuilder clear() {
        groups.clear();
        currentGroup = null;
        return this;
    }

    /**
     * 生成最终 markers 参数字符串
     *
     * @return markers 参数值
     */
    public String build() {
        flushCurrentGroup();
        if (groups.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (MarkerGroup group : groups) {
            String groupStr = group.build();
            if (!groupStr.isEmpty()) {
                if (!sb.isEmpty()) {
                    sb.append("|");
                }
                sb.append(groupStr);
            }
        }
        return sb.toString();
    }

    private void flushCurrentGroup() {
        if (currentGroup != null && !currentGroup.isEmpty()) {
            groups.add(currentGroup);
        }
        currentGroup = null;
    }

    private void ensureGroup() {
        if (currentGroup == null) {
            currentGroup = new MarkerGroup("mid", "0xFF0000", "0");
        }
    }

    /**
     * 标注组
     */
    private static class MarkerGroup {
        private final String style;
        private final List<String> locations = new ArrayList<>();
        private String opacity;

        MarkerGroup(String size, String color, String label) {
            this(size, color, label, null);
        }

        MarkerGroup(String size, String color, String label, String anchor) {
            if (anchor != null && !anchor.isEmpty()) {
                this.style = size + "," + color + "," + label + "," + anchor;
            } else {
                this.style = size + "," + color + "," + label;
            }
        }

        MarkerGroup(String imageUrl) {
            this.style = "-1," + imageUrl + ",0";
        }

        void addPoint(String location) {
            locations.add(location);
        }

        void setOpacity(int opacity) {
            if (opacity < 0 || opacity > 100) {
                throw new IllegalArgumentException("透明度必须在 0-100 之间");
            }
            this.opacity = String.valueOf(opacity);
        }

        boolean isEmpty() {
            return locations.isEmpty();
        }

        String build() {
            if (locations.isEmpty()) {
                return "";
            }
            String locStr = String.join(";", locations);
            if (opacity != null) {
                return style + "," + opacity + ":" + locStr;
            }
            return style + ":" + locStr;
        }
    }
}
