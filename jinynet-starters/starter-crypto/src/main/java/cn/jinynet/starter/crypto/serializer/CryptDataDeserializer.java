package cn.jinynet.starter.crypto.serializer;

import cn.jinynet.starter.crypto.annotation.CryptData;
import cn.jinynet.starter.crypto.handler.CryptHandler;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.io.IOException;
import java.util.List;

/**
 * CryptData属性反序列化器
 */
@Slf4j
public class CryptDataDeserializer extends JsonDeserializer<Object>
        implements ContextualDeserializer {

    private JavaType javaType;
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
    public Object deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        String valueAsString = jsonParser.getValueAsString();
        Class<? extends CryptHandler> cryptHandlerClass = annotation.handler();
        CryptHandler cryptHandler = getCryptHandler(cryptHandlerClass);
        if (cryptHandler == null) {
            log.warn("未找到对应的加密解密处理器：{}", cryptHandlerClass);
            return null;
        }
        return cryptHandler.decode(valueAsString, javaType.getRawClass());
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext deserializationContext, BeanProperty beanProperty) throws JsonMappingException {
        CryptData annotation = beanProperty.getAnnotation(CryptData.class);
        if (annotation != null) {
            this.javaType = beanProperty.getType();
            this.annotation = annotation;
            return this;
        }
        return deserializationContext.findContextualValueDeserializer(beanProperty.getType(), beanProperty);
    }

}
