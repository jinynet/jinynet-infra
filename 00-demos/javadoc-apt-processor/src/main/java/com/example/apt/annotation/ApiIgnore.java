package com.example.apt.annotation;

import java.lang.annotation.*;

/**
 * 标记元素在 API 文档中被忽略
 * <p>
 * 可标注在类或方法上。标注在类上时整个类被忽略；
 * 标注在方法上时该方法不会被提取为 API 操作。
 *
 * @author example
 */
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.SOURCE)
public @interface ApiIgnore {
}
