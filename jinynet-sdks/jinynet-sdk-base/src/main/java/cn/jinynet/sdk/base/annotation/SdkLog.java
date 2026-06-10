package cn.jinynet.sdk.base.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * SDK 调用日志切面注解
 * <p>
 * 标注在第三方接口调用方法上，自动记录：请求参数、返回结果、耗时、异常信息。
 * <p>
 * 使用示例：
 * <pre>
 * &#64;SdkLog(provider = "高德地图", description = "地理编码接口", url = "https://restapi.amap.com/v3/geocode/geo", sensitiveFields = {"key"})
 * public GeoResult geoCode(String address) { ... }
 * </pre>
 *
 * @author jinty
 * @since 1.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface SdkLog {

    /**
     * 日志名称（建议形如「平台-接口」），为空则使用方法签名
     */
    String value() default "";

    /**
     * 同 value，二选一即可
     */
    String name() default "";

    /**
     * 服务提供商（如 "高德地图"、"阿里云"）
     */
    String provider() default "";

    /**
     * 接口描述（如 "地理编码接口"）
     */
    String description() default "";

    /**
     * 接口 URL（可在运行时通过 {@link cn.jinynet.sdk.base.spi.SdkRequestContext} 动态覆盖）
     */
    String url() default "";

    /**
     * 是否记录入参（默认 true）
     */
    boolean logArgs() default true;

    /**
     * 是否记录返回值（默认 true）
     */
    boolean logResult() default true;

    /**
     * 参数敏感字段（命中后脱敏为 ***），支持简单字段名
     */
    String[] sensitiveFields() default {};

    /**
     * 慢调用阈值（毫秒），超过该阈值会以 WARN 级别输出
     */
    long slowThresholdMs() default 3000L;
}
