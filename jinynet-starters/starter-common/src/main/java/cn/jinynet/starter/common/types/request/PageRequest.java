package cn.jinynet.starter.common.types.request;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

/**
 * 分页请求
 */
@Setter

public class PageRequest {
    /**
     * 当前页码，允许范围[1,Integer.MAX_VALUE]，1表示第一页
     */
    @Nullable
    private Integer pageIndex;
    /**
     * 每页条数，允许范围[5,1000]
     */
    @Nullable
    private Integer pageSize;

    /**
     * 排序字段
     */
    @Getter
    @Nullable
    private String orderBy;

    /**
     * 默认值处理
     */
    private static Integer defaultValue(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 当前页码，默认1，第一页index从0开始
     */
    public Integer getPageIndex() {
        return Math.max(defaultValue(this.pageIndex, 1), 1) - 1;
    }

    /**
     * 每页条数，默认10
     */
    public Integer getPageSize() {
        return Math.clamp(defaultValue(this.pageSize, 10), 5, 1000);
    }

    /**
     * 是否自定义排序
     */
    public boolean order() {
        return this.orderBy != null && !this.orderBy.isBlank();
    }
}
