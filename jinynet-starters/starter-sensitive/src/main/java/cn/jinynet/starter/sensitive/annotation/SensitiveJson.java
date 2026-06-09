package cn.jinynet.starter.sensitive.annotation;

import cn.jinynet.starter.sensitive.serializer.DynamicSensitiveSerializer;
import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.*;

/**
 * 字段脱敏注解 - Jackson 序列化支持
 *
 * @author jinty
 * @since 1.0
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@JacksonAnnotationsInside
@JsonSerialize(using = DynamicSensitiveSerializer.class)
public @interface SensitiveJson {
    /**
     * 敏感数据类型
     */
    SensitiveTypeEnum type() default SensitiveTypeEnum.CUSTOM;

    /**
     * 自定义脱敏处理器类
     * 当 type 为 CUSTOM 时使用
     */
    Class<? extends SensitiveHandler> handler() default DefaultCustomHandler.class;

    /**
     * 默认自定义处理器（空实现）
     */
    class DefaultCustomHandler implements SensitiveHandler {
        @Override
        public String desensitize(String value) {
            return value;
        }

        @Override
        public SensitiveTypeEnum getType() {
            return SensitiveTypeEnum.CUSTOM;
        }
    }
}
