package cn.jinynet.starter.sensitive.handler;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;

/**
 * 默认身份证脱敏
 *
 * @author jinty
 * @since 1.0
 */
public class DefaultIdCardHandler implements SensitiveHandler {
    @Override
    public String desensitize(String s) {
        return SensitiveUtil.idCard(s);
    }

    @Override
    public SensitiveTypeEnum getType() {
        return SensitiveTypeEnum.ID_CARD;
    }
}