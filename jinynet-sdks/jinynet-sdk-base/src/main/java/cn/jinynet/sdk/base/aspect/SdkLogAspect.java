package cn.jinynet.sdk.base.aspect;

import cn.jinynet.sdk.base.annotation.SdkLog;
import cn.jinynet.sdk.base.spi.SdkLogCollector;
import cn.jinynet.sdk.base.spi.SdkLogRecord;
import cn.jinynet.sdk.base.spi.SdkRequestContext;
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
 * 方法级注解覆盖类级注解；运行时可通过 {@link SdkRequestContext} 注入 provider/url/description/params 覆盖注解静态字段。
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

        // 解析 provider/description/url：优先运行时上下文 > 注解
        String provider = first(SdkRequestContext.getProvider(), effective.provider());
        String description = first(SdkRequestContext.getDescription(), effective.description());
        String url = first(SdkRequestContext.getUrl(), effective.url());

        // 解析参数：优先上下文参数（map），否则方法入参
        String argsJson;
        if (!effective.logArgs()) {
            argsJson = null;
        } else {
            Map<String, ?> ctxParams = SdkRequestContext.getParams();
            if (ctxParams != null && !ctxParams.isEmpty()) {
                argsJson = formatMap(ctxParams, effective.sensitiveFields());
            } else {
                argsJson = formatArgs(pjp, effective.sensitiveFields());
            }
        }

        // 文本日志：开始
        String prefix = buildPrefix(name, provider, description, url);
        if (effective.logArgs()) {
            log.info("[{}] 调用开始，参数：{}", prefix, argsJson);
        } else {
            log.info("[{}] 调用开始", prefix);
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
                    log.warn("[{}] 调用完成（慢调用），耗时 {}ms，结果：{}", prefix, cost,
                            effective.logResult() ? resultJson : "(未记录返回值)");
                } else {
                    log.info("[{}] 调用完成，耗时 {}ms，结果：{}", prefix, cost,
                            effective.logResult() ? resultJson : "(未记录返回值)");
                }

                publishSafe(name, provider, description, url, targetClass, targetMethod,
                        startTime, cost, slow, true, argsJson, resultJson, null, null);
            } else {
                log.error("[{}] 调用失败，耗时 {}ms，异常：{}",
                        prefix, cost, throwable.getMessage(), throwable);
                publishSafe(name, provider, description, url, targetClass, targetMethod,
                        startTime, cost, slow, false, argsJson, null,
                        throwable.getClass().getName(), throwable.getMessage());
            }

            // 清理运行时上下文
            SdkRequestContext.clear();
        }
    }

    private static String first(String... candidates) {
        if (candidates == null) return null;
        for (String s : candidates) {
            if (s != null && !s.isBlank()) return s;
        }
        return null;
    }

    private String buildPrefix(String name, String provider, String description, String url) {
        StringBuilder sb = new StringBuilder("SDK-").append(name);
        if (provider != null || description != null) {
            sb.append(" | ");
            if (provider != null) sb.append(provider).append(' ');
            if (description != null) sb.append('(').append(description).append(')');
        }
        if (url != null) sb.append(" | ").append(url);
        return sb.toString();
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

    private String formatMap(Map<String, ?> params, String[] sensitiveFields) {
        try {
            Object masked = mask(params, sensitiveFields);
            return objectMapper.writeValueAsString(masked);
        } catch (Exception e) {
            return String.valueOf(params);
        }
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

    private void publishSafe(String name, String provider, String description, String url,
                          String targetClass, String targetMethod,
                          Instant startTime, long costMs, boolean slow, boolean success,
                          String argsJson, String resultJson,
                          String exceptionType, String exceptionMessage) {
        if (collector == null) {
            return;
        }
        try {
            SdkLogRecord record = SdkLogRecord.builder()
                    .name(name)
                    .provider(provider)
                    .description(description)
                    .url(url)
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
            log.warn("[SDK-{}] SdkLogCollector 执行异常：{}", name, t.getMessage(), t);
        }
    }
}
