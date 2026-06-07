package cn.jinynet.starter.crypto.annotation;

import cn.jinynet.starter.crypto.handler.Base64CryptHandler;
import cn.jinynet.starter.crypto.handler.CryptHandler;
import cn.jinynet.starter.crypto.serializer.CryptDataDeserializer;
import cn.jinynet.starter.crypto.serializer.CryptDataSerializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注属性为序列加解密数据，可指定处理器{@link CryptHandler}，默认使用{@link Base64CryptHandler}
 * <p>
 * 序列化时会使用{@link CryptDataSerializer}进行处理，反序列化时会使用{@link CryptDataDeserializer}进行处理
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
@JacksonAnnotationsInside
@JsonDeserialize(using = CryptDataDeserializer.class)
@JsonSerialize(using = CryptDataSerializer.class)
public @interface CryptData {
    /**
     * 加解码处理类
     */
    Class<? extends CryptHandler> handler() default Base64CryptHandler.class;
}
