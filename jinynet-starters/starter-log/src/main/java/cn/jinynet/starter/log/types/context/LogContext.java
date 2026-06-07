package cn.jinynet.starter.log.types.context;

import cn.jinynet.starter.log.utils.TraceIdUtil;
import lombok.Data;

/**
 * 日志上下文，基于ThreadLocal实现线程隔离
 * <p>
 * 存储当前线程的日志上下文信息，包含链路追踪ID、操作人账号/标识、操作来源IP地址
 *
 * @author jinty
 */
@Data
public class LogContext {
    /**
     * ThreadLocal存储日志上下文，保证线程隔离
     */
    private static final ThreadLocal<LogContext> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 链路追踪ID
     */
    private String traceId;

    /**
     * 操作人账号/标识
     */
    private String operator;

    /**
     * 操作来源IP地址
     */
    private String ip;

    /**
     * 私有构造方法，禁止外部实例化
     */
    private LogContext() {
    }

    /**
     * 获取当前线程的日志上下文实例，若不存在则自动创建并初始化TraceId
     *
     * @return com.xxx.log.core.context.LogContext 当前线程的日志上下文
     */
    public static LogContext getInstance() {
        LogContext context = CONTEXT_HOLDER.get();
        if (context == null) {
            context = new LogContext();
            context.setTraceId(TraceIdUtil.generateTraceId());
            CONTEXT_HOLDER.set(context);
        }
        return context;
    }

    /**
     * 清除当前线程的日志上下文，防止内存泄漏
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }
}
