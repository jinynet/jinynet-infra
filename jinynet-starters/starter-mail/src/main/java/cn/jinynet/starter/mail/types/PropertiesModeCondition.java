package cn.jinynet.starter.mail.types;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static cn.jinynet.starter.mail.types.EmailConst.EMAIL_CONF_PREFIX;


/**
 * 属性模式下生效
 *
 * @author jinty
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ConditionalOnProperty(prefix = EMAIL_CONF_PREFIX, name = "mode", havingValue = "properties", matchIfMissing = true)
public @interface PropertiesModeCondition {
}
