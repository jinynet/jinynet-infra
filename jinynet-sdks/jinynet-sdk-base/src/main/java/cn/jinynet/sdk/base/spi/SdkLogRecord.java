package cn.jinynet.sdk.base.spi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * SDK 调用日志的结构化记录
 * <p>
 * 由切面在方法调用完成/失败时生成，并传递给 {@link SdkLogCollector} 供业务方自行消费。
 * 字段均为浅拷贝，业务方如需异步写入（如落库、发 MQ），可直接保存本对象。
 *
 * @author jinty
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SdkLogRecord {

    /**
     * 日志名称（来自 @SdkLog 的 name/value，或方法签名）
     */
    private String name;

    /**
     * 服务提供商（如 "高德地图"）
     */
    private String provider;

    /**
     * 接口描述（如 "地理编码接口"）
     */
    private String description;

    /**
     * 请求 URL（完整地址）
     */
    private String url;

    /**
     * 目标类名（切面拦截到的目标类）
     */
    private String targetClass;

    /**
     * 目标方法名
     */
    private String targetMethod;

    /**
     * 调用开始时间（UTC）
     */
    private Instant startTime;

    /**
     * 本次调用耗时（毫秒）
     */
    private long costMs;

    /**
     * 是否为慢调用（耗时 >= @SdkLog.slowThresholdMs）
     */
    private boolean slow;

    /**
     * 调用是否成功
     */
    private boolean success;

    /**
     * 请求参数（已脱敏，logArgs=false 时为 null）
     */
    private String argsJson;

    /**
     * 返回值 JSON 字符串（logResult=false 或调用失败时为 null）
     */
    private String resultJson;

    /**
     * 异常类名（调用失败时填充）
     */
    private String exceptionType;

    /**
     * 异常消息（调用失败时填充）
     */
    private String exceptionMessage;

    /**
     * 业务方自定义扩展字段（由业务方在 Collector 中填充）
     */
    private Map<String, Object> extra;
}
