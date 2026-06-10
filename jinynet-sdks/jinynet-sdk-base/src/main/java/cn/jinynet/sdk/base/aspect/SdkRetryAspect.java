package cn.jinynet.sdk.base.aspect;

import cn.jinynet.sdk.base.annotation.SdkRetry;
import cn.jinynet.sdk.base.types.exception.SdkException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;

/**
 * SDK 调用异常重试切面
 * <p>
 * 按 {@link SdkRetry} 注解进行环绕增强，发生指定异常时按退避策略自动重试。
 * 方法级注解覆盖类级注解。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@Aspect
public class SdkRetryAspect {

    @Around("@annotation(cn.jinynet.sdk.base.annotation.SdkRetry) || @within(cn.jinynet.sdk.base.annotation.SdkRetry)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        SdkRetry effective = resolveEffective(pjp);
        if (effective == null) {
            return pjp.proceed();
        }

        int maxAttempts = Math.max(1, effective.maxAttempts());
        long backoff = Math.max(0L, effective.backoffMs());
        double multiplier = Math.max(1.0, effective.multiplier());
        long maxBackoff = Math.max(backoff, effective.maxBackoffMs());

        int attempt = 0;
        long currentBackoff = backoff;
        Throwable lastThrowable;

        String name = buildName(pjp);

        while (true) {
            attempt++;
            try {
                Object result = pjp.proceed();
                if (attempt > 1) {
                    log.info("[SDK-{}] 第 {} 次调用成功", name, attempt);
                }
                return result;
            } catch (Throwable t) {
                lastThrowable = t;

                if (attempt >= maxAttempts) {
                    log.warn("[SDK-{}] 已达最大重试次数 {}，终止并抛出异常", name, maxAttempts);
                    throw wrapIfNeeded(t, attempt);
                }
                if (!shouldRetry(t, effective)) {
                    log.warn("[SDK-{}] 异常 {} 不在重试白名单中，第 {} 次调用直接抛出",
                            name, t.getClass().getSimpleName(), attempt);
                    throw wrapIfNeeded(t, attempt);
                }

                long sleepMs = Math.min(currentBackoff, maxBackoff);
                log.warn("[SDK-{}] 第 {} 次调用失败：{}，等待 {}ms 后重试（剩余 {} 次）",
                        name, attempt, t.getMessage(), sleepMs, maxAttempts - attempt);
                if (sleepMs > 0) {
                    try {
                        Thread.sleep(sleepMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw wrapIfNeeded(lastThrowable, attempt);
                    }
                }
                currentBackoff = (long) (currentBackoff * multiplier);
            }
        }
    }

    private SdkRetry resolveEffective(ProceedingJoinPoint pjp) {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        SdkRetry methodAnn = method.getAnnotation(SdkRetry.class);
        if (methodAnn != null) {
            return methodAnn;
        }
        Class<?> clazz = method.getDeclaringClass();
        return clazz.getAnnotation(SdkRetry.class);
    }

    private String buildName(ProceedingJoinPoint pjp) {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        return sig.getDeclaringType().getSimpleName() + "#" + sig.getName();
    }

    private boolean shouldRetry(Throwable t, SdkRetry effective) {
        for (Class<? extends Throwable> noRetry : effective.noRetryOn()) {
            if (noRetry.isInstance(t)) {
                return false;
            }
        }
        Class<? extends Throwable>[] retryOn = effective.retryOn();
        if (retryOn == null || retryOn.length == 0) {
            return t instanceof RuntimeException;
        }
        for (Class<? extends Throwable> c : retryOn) {
            if (c.isInstance(t)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 若异常本身不是 SdkException，则包装为 SdkException 抛出，统一异常语义
     */
    private Throwable wrapIfNeeded(Throwable t, int attempt) {
        if (t instanceof SdkException) {
            return t;
        }
        return new SdkException(
                null,
                t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage(),
                attempt,
                t
        );
    }
}
