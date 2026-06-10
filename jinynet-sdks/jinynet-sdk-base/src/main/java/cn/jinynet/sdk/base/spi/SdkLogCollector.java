package cn.jinynet.sdk.base.spi;

/**
 * SDK 调用日志采集器 — 业务方实现该接口并注册为 Spring Bean 即可接管日志采集。
 * <p>
 * <b>默认行为</b>：若 Spring 容器中不存在该类型 Bean，将注册一个「空实现」，切面仅输出 SLF4J 文本日志。
 * <p>
 * <b>实现示例</b>：
 * <pre>
 * &#64;Component
 * public class MySdkLogCollector implements SdkLogCollector {
 *     &#64;Override
 *     public void collect(SdkLogRecord record) {
 *         // 落库 / 发 Kafka / 写入 Opensearch 等
 *         sdkLogMapper.insert(toEntity(record));
 *     }
 * }
 * </pre>
 *
 * @author jinty
 * @since 1.0
 */
@FunctionalInterface
public interface SdkLogCollector {

    /**
     * 收集一次 SDK 调用日志。
     * <p>
     * 调用路径：切面在 finally 段内同步调用此方法；若业务方需要异步，
     * 请自行在实现内用线程池 / ApplicationEventPublisher 等方式解耦，
     * 不要把耗时阻塞操作放在同步线程里影响原调用性能。
     *
     * @param record 结构化日志记录（非空）
     */
    void collect(SdkLogRecord record);

    /**
     * 空实现：什么也不做。用于容器未提供业务实现时的默认占位。
     */
    static SdkLogCollector noop() {
        return record -> { /* 不做任何事 */ };
    }
}
