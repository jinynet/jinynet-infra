package cn.jinynet.starter.rbac.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import cn.jinynet.starter.rbac.validator.*;

import java.lang.annotation.*;

/**
 * 数据权限校验
 */
@Target({ElementType.PARAMETER, ElementType.FIELD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {DataAuthValidator.class})
@Inherited
public @interface DataAuth {

    // === 必须包含的 3 个属性（JSR 380 规范要求） ===
    // 1. 校验失败的默认提示信息
    String message() default "无此数据权限";

    // 2. 分组校验（可选，用于不同场景的校验，如新增/更新）
    Class<?>[] groups() default {};

    // 3. 负载信息（可选，用于传递额外元数据，极少使用）
    Class<? extends Payload>[] payload() default {};

    // === 自定义可选属性（按需添加，这里添加是否允许为空的属性） ===

    /**
     * 校验服务
     */
    Class<? extends DataAuthService> service();
}
