package cn.jinynet.starter.sensitive.types;

/**
 * 敏感数据处理模式
 *
 * @author jinty
 * @since 1.0
 */
public enum SensitiveModeEnum {
    DESENSITIZE,   // 脱敏模式（默认）
    VIEW_PLAIN     // 查看明文
}
