package cn.jinynet.starter.log.types.context;

import cn.jinynet.starter.log.utils.TraceIdUtil;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 链路追踪上下文，基于ThreadLocal实现线程隔离
 * <p>
 * 存储当前线程的链路追踪信息，包含链路追踪ID、操作人账号/标识、操作来源IP地址
 *
 * @author jinty
 */
@Data
public class TraceContext implements Serializable {

    /**
     * 序列化版本号，保证序列化兼容性
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ThreadLocal容器，存储当前线程的链路上下文实例，实现线程隔离
     */
    private static final ThreadLocal<TraceContext> TRACE_CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 全局链路唯一标识，核心字段，全链路统一透传（32位UUID）
     */
    private String traceId;

    /**
     * 链路片段标识，用于链路分段追踪（适用于分布式/多层调用场景）
     */
    private String spanId;

    /**
     * 当前操作人账号/唯一标识（对接登录体系）
     */
    private String operator;

    /**
     * 操作来源IP地址（客户端/服务端）
     */
    private String ip;

    /**
     * 链路扩展属性，存储自定义链路标签/临时数据，适配个性化业务场景
     */
    private final Map<String, String> extendAttrs = new HashMap<>(8);

    /**
     * 私有构造方法，禁止外部实例化，保证上下文单例性
     */
    private TraceContext() {
    }

    /**
     * 获取当前线程的链路上下文实例，懒加载模式：不存在则自动创建并初始化TraceId
     * 保证每个线程仅持有一个上下文实例，避免重复创建
     *
     * @return com.xxx.log.core.context.TraceContext 当前线程的链路上下文实例，非空
     */
    public static TraceContext getInstance() {
        TraceContext context = TRACE_CONTEXT_HOLDER.get();
        if (Objects.isNull(context)) {
            context = new TraceContext();
            context.initTraceId();
            TRACE_CONTEXT_HOLDER.set(context);
        }
        return context;
    }

    /**
     * 初始化链路上下文，自动生成全局唯一TraceId
     * 私有化方法，仅在实例创建时调用，保证TraceId非空
     */
    private void initTraceId() {
        this.traceId = TraceIdUtil.generateTraceId();
    }

    /**
     * 手动设置全局链路TraceId，覆盖自动生成的TraceId
     * 适用于分布式调用、跨服务链路透传场景（如接收上游服务传递的TraceId）
     *
     * @param traceId 自定义链路唯一标识，不可为null/空串
     */
    public void setTraceId(String traceId) {
        if (Objects.isNull(traceId) || traceId.isBlank()) {
            throw new IllegalArgumentException("TraceId cannot be null or blank");
        }
        this.traceId = traceId;
    }
}
