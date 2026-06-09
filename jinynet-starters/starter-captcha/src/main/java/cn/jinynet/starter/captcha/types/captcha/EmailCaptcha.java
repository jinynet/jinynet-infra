package cn.jinynet.starter.captcha.types.captcha;

import cn.jinynet.starter.captcha.cache.CaptchaMetadata;

/**
 * 邮件验证码
 *
 * @author jinty
 */
public class EmailCaptcha extends AbstractCaptcha {

    public EmailCaptcha(CaptchaMetadata cacheData) {
        super(cacheData);
    }

    public static EmailCaptcha of(String id, String code, long expires) {
        CaptchaMetadata cacheData = CaptchaMetadata.of(id, code, expires);
        return new EmailCaptcha(cacheData);
    }

    /**
     * 获取验证码
     *
     * @return 验证码
     */
    public String getCode() {
        return cacheData.getCode();
    }
}
