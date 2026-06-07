package cn.jinynet.starter.captcha.types.exception;

import cn.jinynet.starter.common.types.exception.BizException;

/**
 * 验证码异常
 *
 * @author jinty
 */
public class CaptchaException extends BizException {
    public CaptchaException(CaptchaBizCode bizCode) {
        super(bizCode);
    }

    public static void throwIf(boolean condition, CaptchaBizCode bizCode) {
        if (condition) {
            throw new CaptchaException(bizCode);
        }
    }
}
