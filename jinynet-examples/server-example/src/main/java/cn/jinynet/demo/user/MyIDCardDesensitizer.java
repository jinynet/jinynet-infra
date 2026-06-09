package cn.jinynet.demo.user;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;

/**
 * 自定义 IDCardDesensitizer
 *
 * @author jinty
 * @since 1.0
 */
public class MyIDCardDesensitizer implements SensitiveHandler {
    @Override
    public String desensitize(String original) {
        return "xxxxxxxxxx";
    }
    @Override
    public SensitiveTypeEnum getType() {
        return SensitiveTypeEnum.ID_CARD;
    }
}
