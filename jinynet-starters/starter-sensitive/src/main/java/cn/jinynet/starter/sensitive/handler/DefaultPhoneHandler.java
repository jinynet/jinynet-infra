package cn.jinynet.starter.sensitive.handler;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import cn.jinynet.starter.sensitive.utils.SensitiveUtil;

/**
 * 默认手机号脱敏
 *
 * @author jinty
 * @since 1.0
 */
public class DefaultPhoneHandler implements SensitiveHandler {
    @Override
    public String desensitize(String s) {
        return s == null || s.length() != 11 ? s : SensitiveUtil.phone(s);
    }

    @Override
    public SensitiveTypeEnum getType() {
        return SensitiveTypeEnum.PHONE;
    }
}
