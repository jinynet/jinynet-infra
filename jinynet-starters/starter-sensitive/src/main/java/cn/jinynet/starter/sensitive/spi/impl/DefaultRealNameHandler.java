package cn.jinynet.starter.sensitive.spi.impl;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;

/**
 * 真实姓名脱敏处理器
 *
 * @author jinty
 * @since 1.0
 */
public class DefaultRealNameHandler implements SensitiveHandler {
    @Override
    public String desensitize(String original) {
        return SensitiveUtil.realName(original);
    }

    @Override
    public SensitiveTypeEnum getType() {
        return SensitiveTypeEnum.REAL_NAME;
    }
}
