package cn.jinynet.starter.sensitive.annotation;

import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;

import java.lang.annotation.*;

/**
 * 字段脱敏注解
 *
 * @author jinty
 * @since 1.0
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveField {
    SensitiveTypeEnum type();

}
