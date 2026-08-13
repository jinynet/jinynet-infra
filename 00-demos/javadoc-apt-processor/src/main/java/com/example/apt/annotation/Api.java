package com.example.apt.annotation;

import java.lang.annotation.*;

/**
 * 标记一个类为 API 服务
 * <p>
 * 被此注解标记的类，其 public 方法将被 APT 处理器扫描，
 * 提取 Javadoc 并生成接口文档元数据。
 *
 * @author example
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface Api {

    /**
     * 分组名称，用于按组过滤 API
     */
    String[] value() default {};
}
