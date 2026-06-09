package cn.jinynet.starter.sensitive.spi;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 敏感字段缓存
 *
 * @author jinty
 * @since 1.0
 */
public interface SensitiveFieldCache {
    /**
     * 从缓存获取
     */
    List<Field> get(Class<?> clazz);

    /**
     * 放入缓存
     */
    void put(Class<?> clazz, List<Field> fields);

    /**
     * 清空缓存
     */
    void clear();
}
