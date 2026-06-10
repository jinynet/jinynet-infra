package cn.jinynet.sdk.base.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * SDK 调用异常重试注解
 * <p>
 * 标注在第三方接口调用方法上，发生指定异常时按策略自动重试。
 * <p>
 * 使用示例：
 * <pre>
 * &#64;SdkRetry(maxAttempts = 3, backoffMs = 500, retryOn = {IOException.class, SdkException.class})
 * public GeoResult geoCode(String address) { ... }
 * </pre>
 *
 * @author jinty
 * @since 1.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface SdkRetry {

    /**
     * 最大尝试次数（含首次调用），默认 3 次
     */
    int maxAttempts() default 3;

    /**
     * 首次重试前等待毫秒数（固定退避起始值）
     */
    long backoffMs() default 500L;

    /**
     * 退避倍数（1.0 表示固定间隔，2.0 表示指数退避）
     */
    double multiplier() default 1.0;

    /**
     * 最大退避上限（毫秒），防止指数退避无限增长
     */
    long maxBackoffMs() default 10000L;

    /**
     * 需要重试的异常类型（空数组表示所有 RuntimeException 均重试）
     */
    Class<? extends Throwable>[] retryOn() default {};

    /**
     * 不重试的异常类型（优先级高于 retryOn）
     */
    Class<? extends Throwable>[] noRetryOn() default {};
}
