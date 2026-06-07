package cn.jinynet.starter.crypto.handler;

import cn.jinynet.starter.common.utils.NumUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Array;

/**
 * 加密解密处理接口
 *
 * @author jinty
 */
public interface CryptHandler {
    /**
     * 分割符
     */
    String SPLIT = ";";

    /**
     * 加密
     *
     * @param value 需要加密的对象
     * @param <T>   仅支持 String、Number、String[]、Number[] 类型
     */
    <T> String encode(T value);

    /**
     * 解密
     *
     * @param value 需要解密的对象
     */
    String decode(String value);

    /**
     * 将字符串反序列化为对象（支持 ; 分割的数组）
     *
     * @param rawValue 原始字符串
     * @param tClass   目标对象类型
     * @param <T>      仅支持 String、Number、String[]、Number[] 类型
     * @return 目标对象
     */
    default <T> T decode(String rawValue, Class<T> tClass) {
        if (StringUtils.isEmpty(rawValue)) {
            return null;
        }
        if (tClass.isArray()) {
            // 处理数组类型
            Class<?> componentType = tClass.getComponentType();
            String[] parts = rawValue.split(SPLIT);
            Object array = Array.newInstance(componentType, parts.length);

            for (int i = 0; i < parts.length; i++) {
                String value = decode(parts[i]);
                Object element = parseValue(value, componentType);
                Array.set(array, i, element);
            }
            return (T) array;
        } else {
            // 处理单个对象
            String value = decode(rawValue);
            return (T) parseValue(value, tClass);
        }
    }


    /**
     * 将对象序列化为字符串（支持 ; 分割的数组）
     *
     * @param value  需要序列化的对象
     * @param tClass 目标对象类型
     * @param <T>    仅支持 String、Number、String[]、Number[] 类型
     */
    default <T> String serializeToString(T value, Class<?> tClass) {
        if (tClass.isArray()) {
            // 处理数组类型
            int length = Array.getLength(value);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < length; i++) {
                sb.append(Array.get(value, i));
                if (i < length - 1) sb.append(SPLIT);
            }
            return sb.toString();
        } else {
            // 处理单个对象
            return value.toString();
        }
    }

    /**
     * 解析单个对象， 支持 Number 类型、String 类型
     *
     * @param value      需要解析的对象
     * @param targetType 目标对象类型，只支持 Number 类型、String 类型
     * @return 解析后的对象
     */
    default Object parseValue(String value, Class<?> targetType) {
        if (targetType == String.class) {
            return value;
        } else if (Number.class.isAssignableFrom(targetType)) {
            return NumUtils.parse(value, targetType);
        } else {
            throw new IllegalArgumentException("Unsupported type: " + targetType);
        }
    }
}
