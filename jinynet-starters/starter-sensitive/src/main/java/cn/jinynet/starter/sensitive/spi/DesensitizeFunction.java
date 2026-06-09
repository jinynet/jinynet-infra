package cn.jinynet.starter.sensitive.spi;

/**
 * 自定义脱敏处理器
 *
 * @author jinty
 * @since 1.0
 */
@FunctionalInterface
public interface DesensitizeFunction {
    String desensitize(String value);
}
