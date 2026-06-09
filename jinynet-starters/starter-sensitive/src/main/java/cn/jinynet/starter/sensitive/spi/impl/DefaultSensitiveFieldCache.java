package cn.jinynet.starter.sensitive.spi.impl;

import cn.jinynet.starter.sensitive.spi.SensitiveFieldCache;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认敏感字段缓存
 *
 * @author jinty
 * @since 1.0
 */
public class DefaultSensitiveFieldCache  implements SensitiveFieldCache  {
    private final Map<Class<?>, List<Field>> CACHE = new ConcurrentHashMap<>();

    @Override
    public List<Field> get(Class<?> clazz) {
        return CACHE.get(clazz);
    }

    @Override
    public void put(Class<?> clazz, List<Field> fields) {
        CACHE.put(clazz, Collections.unmodifiableList(fields));
    }

    @Override
    public void clear() {
        CACHE.clear();
    }
}
