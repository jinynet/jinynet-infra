package cn.jinynet.starter.sensitive.core;

import cn.jinynet.starter.sensitive.annotation.Sensitive;
import cn.jinynet.starter.sensitive.annotation.SensitiveField;
import cn.jinynet.starter.sensitive.spi.LogHandler;
import cn.jinynet.starter.sensitive.spi.PermissionHandler;
import cn.jinynet.starter.sensitive.spi.SensitiveFieldCache;
import cn.jinynet.starter.sensitive.types.SensitiveModeEnum;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 敏感数据切面
 *
 * @author jinty
 * @since 1.0
 */
@Aspect
@RequiredArgsConstructor
public class SensitiveAspect {
    private final SensitiveHandlerFactory factory;
    private final PermissionHandler permissionHandler;
    private final LogHandler logHandler;
    private final SensitiveFieldCache sensitiveFieldCache;

    /**
     * 敏感数据处理 - 方法级别
     */
    @SneakyThrows
    @Around("@annotation(sensitive)")
    public Object doSensitive(ProceedingJoinPoint point, Sensitive sensitive) {
        Object result = point.proceed();

        if (result == null) {
            return null;
        }

        SensitiveModeEnum mode = sensitive.mode();
        String bizType = sensitive.bizType();
        boolean checkPermission = sensitive.checkPermission();

        // 构建上下文
        SensitiveContext context = new SensitiveContext();
        context.setMode(mode);
        context.setBizType(bizType);

        // 权限检查
        boolean hasPermission = !checkPermission || permissionHandler.hasPermission(context);

        // 处理对象字段
        processObject(result, mode, hasPermission, context);

        // 记录日志
        if (mode == SensitiveModeEnum.VIEW_PLAIN) {
            logHandler.log(context, hasPermission);
        }

        return result;
    }

    /**
     * 递归处理对象中的敏感字段
     */
    private void processObject(Object obj, SensitiveModeEnum mode, boolean hasPermission, SensitiveContext context) {
        if (obj == null) {
            return;
        }

        Class<?> clazz = obj.getClass();

        // 跳过系统类
        if (clazz.getName().startsWith("java.") || clazz.getName().startsWith("javax.")) {
            return;
        }

        List<Field> sensitiveFields = sensitiveFieldCache.get(clazz);
        if (sensitiveFields == null) {
            sensitiveFields = findSensitiveFields(clazz);
            sensitiveFieldCache.put(clazz, sensitiveFields);
        }

        for (Field field : sensitiveFields) {
            try {
                field.setAccessible(true);
                Object value = field.get(obj);

                if (value == null) {
                    continue;
                }

                SensitiveField sf = field.getAnnotation(SensitiveField.class);
                var handler = factory.getHandler(sf.type());

                if (handler != null) {
                    if (mode == SensitiveModeEnum.DESENSITIZE || !hasPermission) {
                        // 脱敏模式或无权限：设置为脱敏值
                        String plainText = value.toString();
                        field.set(obj, handler.desensitize(plainText));
                    }
                    // 有权限且为 VIEW_PLAIN 模式：保持原值不变
                }

            } catch (Exception e) {
                // 忽略单个字段的处理错误
            }
        }
    }

    /**
     * 查找所有带 @SensitiveField 注解的字段
     */
    private List<Field> findSensitiveFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        while (clazz != null && !clazz.getName().startsWith("java.")) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(SensitiveField.class)) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            clazz = clazz.getSuperclass();
        }
        return fields;
    }
}