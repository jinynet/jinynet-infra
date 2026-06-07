package cn.jinynet.starter.captcha.core;


import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.types.captcha.ImgCaptcha;
import lombok.Getter;

/**
 * 图形验证码服务
 */
public abstract class AbstractImgCaptchaService extends AbstractCaptchaService {
    protected AbstractImgCaptchaService(String cachePrefix, CaptchaCache captchaCache) {
        super(cachePrefix, captchaCache);
    }

    /**
     * 创建验证码
     *
     * @return 图片验证码信息
     */
    public abstract ImgCaptcha create();
}
