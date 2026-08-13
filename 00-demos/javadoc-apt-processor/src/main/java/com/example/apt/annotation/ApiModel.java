package com.example.apt.annotation;

import java.lang.annotation.*;

/**
 * 标记一个类为 API 模型 (DTO / Entity)
 * <p>
 * 被此注解标记的类，其字段级 Javadoc 将被 APT 处理器提取，
 * 生成模型元数据用于 OpenAPI Schema 的字段描述。
 *
 * <p>与 {@link Api} 的区别：
 * <ul>
 *   <li>{@code @Api} — 标记控制器类，提取方法级 Javadoc (接口文档)</li>
 *   <li>{@code @ApiModel} — 标记模型类，提取字段级 Javadoc (Schema 文档)</li>
 * </ul>
 *
 * @author example
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface ApiModel {

    /**
     * 分组名称，用于按组过滤模型
     */
    String[] value() default {};
}
