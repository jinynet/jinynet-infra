package cn.jinynet.starter.sensitive.serializer;

import cn.jinynet.starter.sensitive.annotation.SensitiveJson;
import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态敏感字段序列化器
 * 根据注解中的 type 参数动态选择脱敏策略
 *
 * @author jinty
 * @since 1.0
 */
@NoArgsConstructor
public class DynamicSensitiveSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private SensitiveTypeEnum sensitiveType;
    private SensitiveHandler sensitiveHandler;
    private final StringSerializer delegate = new StringSerializer();

    // 缓存自定义处理器实例
    private static final ConcurrentHashMap<Class<? extends SensitiveHandler>, SensitiveHandler> HANDLER_CACHE = new ConcurrentHashMap<>();

    public DynamicSensitiveSerializer(SensitiveTypeEnum type, Class<? extends SensitiveHandler> handlerClass) {
        this.sensitiveType = type;
        if (handlerClass != null && handlerClass != SensitiveJson.DefaultCustomHandler.class) {
            this.sensitiveHandler = getOrCreateHandler(handlerClass);
        }
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        String desensitized = applyDesensitization(value);
        delegate.serialize(desensitized, gen, serializers);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        SensitiveJson annotation = property.getAnnotation(SensitiveJson.class);
        if (annotation != null) {
            return new DynamicSensitiveSerializer(annotation.type(), annotation.handler());
        }
        return this;
    }

    private String applyDesensitization(String value) {
        // 优先使用自定义处理器
        if (sensitiveHandler != null) {
            return sensitiveHandler.desensitize(value);
        }

        // 使用内置脱敏规则
        if (sensitiveType == null) {
            return value;
        }

        return switch (sensitiveType) {
            case PHONE -> SensitiveUtil.phone(value);
            case ID_CARD -> SensitiveUtil.idCard(value);
            case EMAIL -> SensitiveUtil.email(value);
            case REAL_NAME -> SensitiveUtil.realName(value);
            case BANK_CARD -> SensitiveUtil.bankCard(value);
            case CUSTOM -> value; // 如果没有指定 handler，返回原值
        };
    }

    private SensitiveHandler getOrCreateHandler(Class<? extends  SensitiveHandler> handlerClass) {
        return HANDLER_CACHE.computeIfAbsent(handlerClass, clazz -> {
            try {
                return clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create custom handler: " + clazz.getName(), e);
            }
        });
    }
}
