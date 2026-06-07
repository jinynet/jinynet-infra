package cn.jinynet.starter.web.annotation;

import cn.jinynet.starter.crypto.handler.Base64CryptHandler;
import cn.jinynet.starter.crypto.handler.CryptHandler;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Target(ElementType.PARAMETER)
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface CryptArg {
    /**
     * 加解码处理类
     */
    Class<? extends CryptHandler> handler() default Base64CryptHandler.class;
}
