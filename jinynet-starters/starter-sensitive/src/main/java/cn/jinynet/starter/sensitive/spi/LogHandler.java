package cn.jinynet.starter.sensitive.spi;

import cn.jinynet.starter.sensitive.core.SensitiveContext;

/**
 * 日志记录扩展
 *
 * @author jinty
 * @since 1.0
 */
@FunctionalInterface
public interface LogHandler {
    /**
     * 日志记录
     *
     * @param context 上下文
     * @param success 是否成功
     */
     void log(SensitiveContext context, boolean success);
}
