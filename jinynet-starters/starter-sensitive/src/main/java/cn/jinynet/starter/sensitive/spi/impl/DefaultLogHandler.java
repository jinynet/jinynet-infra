package cn.jinynet.starter.sensitive.spi.impl;

import cn.jinynet.starter.sensitive.core.SensitiveContext;
import cn.jinynet.starter.sensitive.spi.LogHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * 默认日志处理
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class DefaultLogHandler implements LogHandler {
    @Override
    public void log(SensitiveContext context, boolean success) {
        log.info("日志记录：{} {} {}", context.getBizType(), context.getBizId(), success);
    }
}
