package cn.jinynet.starter.captcha.core;

import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.types.captcha.SliderCaptcha;

/**
 * 抽象滑块验证码服务
 *
 * @author jinty
 * @since 1.0
 */
public abstract class AbstractSliderCaptchaService extends AbstractCaptchaService {
    protected AbstractSliderCaptchaService(String cachePrefix, CaptchaCache captchaCache) {
        super(cachePrefix, captchaCache);
    }

    /**
     * 创建验证码
     *
     * @return 图片验证码信息
     */
    public abstract SliderCaptcha create();
}
