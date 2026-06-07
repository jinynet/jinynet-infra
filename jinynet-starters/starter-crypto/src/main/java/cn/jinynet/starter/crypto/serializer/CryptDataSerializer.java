package cn.jinynet.starter.crypto.serializer;


import cn.jinynet.starter.crypto.annotation.CryptData;
import cn.jinynet.starter.crypto.handler.CryptHandler;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.io.IOException;
import java.util.List;

/**
 * CryptData属性序列化器
 *
 * @author jinty
 */
@Slf4j
public class CryptDataSerializer extends JsonSerializer<Object> implements ContextualSerializer {

    private CryptData annotation;

    @Lazy
    @Autowired
    @Setter
    private List<CryptHandler> cryptHandlers;

    private CryptHandler getCryptHandler(Class<? extends CryptHandler> cryptHandlerClass) {
        if (cryptHandlerClass == null) {
            return null;
        }
        return cryptHandlers.stream()
                .filter(cryptHandler -> cryptHandler.getClass().equals(cryptHandlerClass))
                .findFirst().orElse(null);
    }

    @Override
    public void serialize(Object value, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (value == null) {
            jsonGenerator.writeObject(null);
            return;
        }
        Class<? extends CryptHandler> cryptHandlerClass = annotation.handler();

        CryptHandler cryptHandler = getCryptHandler(cryptHandlerClass);
        if (cryptHandler == null) {
            log.warn("未找到对应的加密解密处理器：{}", cryptHandlerClass);
            jsonGenerator.writeObject(value);
        } else {
            String encode = cryptHandler.encode(value);
            jsonGenerator.writeString(encode);
        }

    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider serializerProvider, BeanProperty beanProperty) throws JsonMappingException {
        CryptData annotation = beanProperty.getAnnotation(CryptData.class);
        if (annotation != null) {
            this.annotation = annotation;
            return this;
        }
        return serializerProvider.findValueSerializer(beanProperty.getType(), beanProperty);
    }

}
