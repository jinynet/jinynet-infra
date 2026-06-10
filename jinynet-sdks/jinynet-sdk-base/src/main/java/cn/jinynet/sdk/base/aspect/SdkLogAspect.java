package cn.jinynet.sdk.base.aspect;

import cn.jinynet.sdk.base.annotation.SdkLog;
import cn.jinynet.sdk.base.spi.SdkLogCollector;
import cn.jinynet.sdk.base.spi.SdkLogRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * SDK 调用日志切面
 * <p>
 * 按 {@link SdkLog} 注解进行环绕增强：
 * <ol>
 *     <li>以 SLF4J 输出文本日志（默认保留）</li>
 *     <li>构建结构化 {@link SdkLogRecord}，并回调业务方提供的 {@link SdkLogCollector}（可选）</li>
 * </ol>
 * 方法级注解覆盖类级注解。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@Aspect
public class SdkLogAspect {

    private final ObjectMapper objectMapper;
    private final SdkLogCollector collector;

    public SdkLogAspect(ObjectMapper objectMapper, SdkLogCollector collector) {
        this.objectMapper = objectMapper;
        this.collector = collector;
    }

    @Around("@annotation(cn.jinynet.sdk.base.annotation.SdkLog) || @within(cn.jinynet.sdk.base.annotation.SdkLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        SdkLog effective = resolveEffective(pjp);
        if (effective == null) {
            return pjp.proceed();
        }

        long start = System.currentTimeMillis();
        Instant startTime = Instant.now();
        String name = resolveName(pjp, effective);
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String targetClass = sig.getDeclaringType().getSimpleName();
        String targetMethod = sig.getName();

        String argsJson = effective.logArgs() ? formatArgs(pjp, effective.sensitiveFields()) : null;

        // 文本日志：开始
        if (effective.logArgs()) {
            log.info("[SDK-{}] 调用开始，参数：{}", name, argsJson);
        } else {
            log.info("[SDK-{}] 调用开始", name);
        }

        Object result = null;
        Throwable throwable = null;
        try {
            result = pjp.proceed();
            return result;
        } catch (Throwable t) {
            throwable = t;
            throw t;
        } finally {
            long cost = System.currentTimeMillis() - start;
            boolean slow = cost >= effective.slowThresholdMs();
            boolean success = throwable == null;

            // 文本日志：完成 / 失败
            if (success) {
                String resultJson = effective.logResult() ? safeToJson(result) : null;
                if (slow) {
                    log.warn("[SDK-{}] 调用完成（慢调用），耗时 {}ms，结果：{}", name, cost,
                            effective.logResult() ? resultJson : "(未记录返回值)");
                } else {
                    log.info("[SDK-{}] 调用完成，耗时 {}ms，结果：{}", name, cost,
                            effective.logResult() ? resultJson : "(未记录返回值)");
                }

                // 回调采集器（避免耗时异常影响主流程）
                publishSafe(name, targetClass, targetMethod, startTime, cost, slow, true,
                        argsJson, resultJson, null, null);
            } else {
                log.error("[SDK-{}] 调用失败，耗时 {}ms，异常：{}",
                        name, cost, throwable.getMessage(), throwable);
                publishSafe(name, targetClass, targetMethod, startTime, cost, slow, false,
                        argsJson, null,
                        throwable.getClass().getName(), throwable.getMessage());
            }
        }
    }

    private SdkLog resolveEffective(ProceedingJoinPoint pjp) {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        SdkLog methodAnn = method.getAnnotation(SdkLog.class);
        if (methodAnn != null) {
            return methodAnn;
        }
        Class<?> clazz = method.getDeclaringClass();
        return clazz.getAnnotation(SdkLog.class);
    }

    private String resolveName(ProceedingJoinPoint pjp, SdkLog sdkLog) {
        String n = hasText(sdkLog.name()) ? sdkLog.name() : sdkLog.value();
        if (hasText(n)) {
            return n;
        }
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        return sig.getDeclaringType().getSimpleName() + "#" + sig.getName();
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private String formatArgs(ProceedingJoinPoint pjp, String[] sensitiveFields) {
        Object[] args = pjp.getArgs();
        if (args == null || args.length == 0) {
            return "[]";
        }
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String[] paramNames = sig.getParameterNames();
        return IntStream.range(0, args.length)
                .mapToObj(i -> {
                    String name = paramNames != null && i < paramNames.length ? paramNames[i] : ("arg" + i);
                    Object masked = mask(args[i], sensitiveFields);
                    return "\"" + name + "\":" + safeToJson(masked);
                })
                .collect(Collectors.joining(",", "{", "}"));
    }

    @SuppressWarnings("unchecked")
    private Object mask(Object obj, String[] sensitiveFields) {
        if (obj == null || sensitiveFields == null || sensitiveFields.length == 0) {
            return obj;
        }
        if (obj instanceof Map<?, ?> map) {
            return map.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    e -> isSensitive(String.valueOf(e.getKey()), sensitiveFields) ? "***" : mask(e.getValue(), sensitiveFields),
                    (a, b) -> a,
                    java.util.LinkedHashMap::new
            ));
        }
        if (obj instanceof Collection<?> col) {
            return col.stream().map(it -> mask(it, sensitiveFields)).collect(Collectors.toList());
        }
        if (obj.getClass().isArray()) {
            return Arrays.stream((Object[]) obj).map(it -> mask(it, sensitiveFields)).toArray();
        }
        return obj;
    }

    private boolean isSensitive(String name, String[] sensitiveFields) {
        if (name == null) return false;
        String lower = name.toLowerCase();
        for (String s : sensitiveFields) {
            if (s != null && lower.contains(s.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String safeToJson(Object obj) {
        if (obj == null) return "null";
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    /**
     * 发布结构化日志记录；任何异常都只记录文本日志，绝不污染原调用流程。
     */
    private void publishSafe(String name, String targetClass, String targetMethod,
                             Instant startTime, long costMs, boolean slow, boolean success,
                             String argsJson, String resultJson,
                             String exceptionType, String exceptionMessage) {
        if (collector == null) {
            return;
        }
        try {
            SdkLogRecord record = SdkLogRecord.builder()
                    .name(name)
                    .targetClass(targetClass)
                    .targetMethod(targetMethod)
                    .startTime(startTime)
                    .costMs(costMs)
                    .slow(slow)
                    .success(success)
                    .argsJson(argsJson)
                    .resultJson(resultJson)
                    .exceptionType(exceptionType)
                    .exceptionMessage(exceptionMessage)
                    .build();
            collector.collect(record);
        } catch (Throwable t) {
            // 业务采集器自身异常不影响主流程，仅打一条 warn 提示
            log.warn("[SDK-{}] SdkLogCollector 执行异常：{}", name, t.getMessage(), t);
        }
    }
}
