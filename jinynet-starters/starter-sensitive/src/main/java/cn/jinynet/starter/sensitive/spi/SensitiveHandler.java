package cn.jinynet.starter.sensitive.spi;

import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;

/**
 * 脱敏规则扩展
 *
 * @author jinty
 * @since 1.0
 */
public interface SensitiveHandler extends DesensitizeFunction {
    /**
     * 脱敏
     *
     * @param original 原始数据
     * @return 脱敏后的数据
     */
    String desensitize(String original);

    /**
     * 获取类型
     *
     * @return 类型
     */
    default SensitiveTypeEnum getType(){
        return SensitiveTypeEnum.CUSTOM;
    }

    /**
     * 是否支持该类型（用于自定义类型判断）
     *
     * @param type 类型
     * @return true: 支持
     */
    default boolean supports(SensitiveTypeEnum type) {
        return getType() == type;
    }
}
