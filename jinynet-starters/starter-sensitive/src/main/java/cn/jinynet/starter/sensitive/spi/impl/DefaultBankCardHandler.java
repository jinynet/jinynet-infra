package cn.jinynet.starter.sensitive.spi.impl;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;

/**
 * 银行卡号脱敏处理器
 *
 * @author jinty
 * @since 1.0
 */
public class DefaultBankCardHandler implements SensitiveHandler {
    @Override
    public String desensitize(String original) {
        return SensitiveUtil.bankCard(original);
    }

    @Override
    public SensitiveTypeEnum getType() {
        return SensitiveTypeEnum.BANK_CARD;
    }
}
