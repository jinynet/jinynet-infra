package cn.jinynet.starter.captcha.core;

import cn.hutool.core.util.RandomUtil;
import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.cache.EmailCaptchaLimitCache;
import cn.jinynet.starter.captcha.types.captcha.EmailCaptcha;
import cn.jinynet.starter.captcha.types.exception.CaptchaBizCode;
import cn.jinynet.starter.captcha.types.exception.CaptchaException;
import cn.jinynet.starter.captcha.types.properties.EmailCaptchaProperties;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

/**
 * 邮件验证码服务
 * <p>
 * 提供邮件验证码生成、发送功能
 *
 * @author jinty
 */
@Slf4j
public class EmailCaptchaService extends AbstractCaptchaService {
    @Getter
    private final EmailCaptchaProperties properties;

    private final EmailCaptchaLimitCache emailCaptchaLimitCache;

    public EmailCaptchaService(EmailCaptchaProperties properties, CaptchaCache captchaCache, EmailCaptchaLimitCache emailCaptchaLimitCache) {
        super(properties.getPrefix(), captchaCache);
        this.properties = properties;
        this.emailCaptchaLimitCache = emailCaptchaLimitCache;
    }

    public String genCode(int length) {
        return RandomUtil.randomNumbers(length);
    }

    /**
     * 验证码间隔
     *
     * @param email 邮箱
     * @param biz   业务
     */
    public void checkInterval(String email, String biz) {
        CaptchaException.throwIf(emailCaptchaLimitCache.isInterval(email, biz), CaptchaBizCode.LIMIT);
    }

    public void checkInterval(String email) {
        CaptchaException.throwIf(emailCaptchaLimitCache.isInterval(email, ""), CaptchaBizCode.LIMIT);
    }

    /**
     * 生成验证码（自动缓存）
     *
     * @return 验证码
     */
    @SneakyThrows
    @Override
    public EmailCaptcha create() {
        return create(properties.getLength());
    }

    /**
     * 生成自定义长度验证码（自动缓存）
     *
     * @param length 验证码长度
     * @return 验证码
     */
    public EmailCaptcha create(int length) {
        String code = genCode(length);
        String captchaId = genCaptchaId();
        EmailCaptcha emailCaptcha = EmailCaptcha.of(captchaId, code, properties.getTimeout());
        captchaCache().set(properties.getPrefix(), captchaId, emailCaptcha.getCacheData());
        return emailCaptcha;
    }


    /**
     * 验证码验证
     *
     * @param id   验证码ID
     * @param code 验证码
     */
    @Override
    public void validate(String id, String code) {
        if (!properties.isValidate()) {
            log.warn("验证码未开启");
            captchaCache().delete(properties.getPrefix(), id);
            return;
        }
        super.validate(id, code);
    }
}
