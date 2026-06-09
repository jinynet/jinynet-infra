package cn.jinynet.starter.sensitive.annotation;

import cn.jinynet.starter.sensitive.types.SensitiveModeEnum;

import java.lang.annotation.*;

/**
 * 接口 / 方法脱敏注解
 *
 * @author jinty
 * @since 1.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sensitive {
    /**
     * 脱敏模式
     *
     * @return 默认脱敏
     */
    SensitiveModeEnum mode() default SensitiveModeEnum.DESENSITIZE;

    /**
     * 业务类型
     *
     * @return 业务类型
     */
    String bizType() default "";

    /**
     * 是否检查权限
     *
     * @return 默认检查
     */
    boolean checkPermission() default true;
}
