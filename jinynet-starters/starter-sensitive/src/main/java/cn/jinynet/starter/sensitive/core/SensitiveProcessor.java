package cn.jinynet.starter.sensitive.core;

import cn.jinynet.starter.sensitive.annotation.SensitiveField;
import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveModeEnum;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * 敏感数据处理工具类 - 业务逻辑使用
 *
 * @author jinty
 * @since 1.0
 */
public class SensitiveProcessor {

    /**
     * 脱敏处理
     *
     * @param value 原始值
     * @param type  敏感类型
     * @return 脱敏后的值
     */
    public static String desensitize(String value, SensitiveTypeEnum type) {
        if (value == null) {
            return null;
        }

        return switch (type) {
            case PHONE -> SensitiveUtil.phone(value);
            case ID_CARD -> SensitiveUtil.idCard(value);
            case EMAIL -> SensitiveUtil.email(value);
            case REAL_NAME -> SensitiveUtil.realName(value);
            case BANK_CARD -> SensitiveUtil.bankCard(value);
            case CUSTOM -> value; // 自定义类型需要调用重载方法
        };
    }

    /**
     * 使用自定义处理器脱敏
     *
     * @param value   原始值
     * @param handler 自定义处理器
     * @return 脱敏后的值
     */
    public static String desensitize(String value, SensitiveHandler handler) {
        if (value == null || handler == null) {
            return value;
        }
        return handler.desensitize(value);
    }

    /**
     * 处理对象脱敏
     *
     * @param obj      待处理对象
     * @param mode     脱敏模式
     * @param hasPermission 是否有权限查看明文
     * @param context  上下文
     */
    public static void processObject(Object obj, SensitiveModeEnum mode, boolean hasPermission, SensitiveContext context) {
        if (obj == null) {
            return;
        }

        if (obj instanceof Collection<?> collection) {
            collection.forEach(item -> processObject(item, mode, hasPermission, context));
        } else if (obj.getClass().isArray()) {
            Object[] array = (Object[]) obj;
            for (Object item : array) {
                processObject(item, mode, hasPermission, context);
            }
        } else {
            processSingleObject(obj, mode, hasPermission, context);
        }
    }

    /**
     * 处理单个对象
     */
    private static void processSingleObject(Object obj, SensitiveModeEnum mode, boolean hasPermission, SensitiveContext context) {
        if (obj == null || isBasicType(obj)) {
            return;
        }

        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            SensitiveField annotation = field.getAnnotation(SensitiveField.class);
            if (annotation == null) {
                continue;
            }

            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                if (!(value instanceof String strValue) || strValue == null) {
                    continue;
                }

                // VIEW_PLAIN 模式：根据权限决定是否脱敏
                if (mode == SensitiveModeEnum.VIEW_PLAIN) {
                    if (!hasPermission) {
                        String desensitized = desensitize(strValue, annotation.type());
                        field.set(obj, desensitized);
                    }
                }
                // DESENSITIZE 模式：始终脱敏
                else if (mode == SensitiveModeEnum.DESENSITIZE) {
                    String desensitized = desensitize(strValue, annotation.type());
                    field.set(obj, desensitized);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("处理敏感字段失败: " + field.getName(), e);
            }
        }
    }

    /**
     * 判断是否是基本类型
     */
    private static boolean isBasicType(Object obj) {
        Class<?> clazz = obj.getClass();
        return clazz.isPrimitive() 
            || clazz == String.class 
            || Number.class.isAssignableFrom(clazz)
            || Boolean.class.isAssignableFrom(clazz)
            || Character.class.isAssignableFrom(clazz);
    }
}
