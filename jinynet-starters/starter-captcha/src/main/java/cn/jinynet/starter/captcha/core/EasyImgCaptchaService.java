package cn.jinynet.starter.captcha.core;


import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.types.captcha.ImgCaptcha;
import cn.jinynet.starter.captcha.types.properties.EasyCaptchaProperties;
import com.wf.captcha.*;
import com.wf.captcha.base.Captcha;
import lombok.extern.slf4j.Slf4j;

/**
 * 基于EasyCaptcha实现的图形验证码服务
 * <p>
 * <a href="https://gitee.com/ele-admin/EasyCaptcha">EasyCaptcha</a> Java开源图形验证码，支持gif、中文、算术等类型
 *
 * @author jinty
 */
@Slf4j
public class EasyImgCaptchaService extends AbstractImgCaptchaService {
    private final EasyCaptchaProperties properties;

    public EasyImgCaptchaService(EasyCaptchaProperties properties, CaptchaCache captchaCache) {
        super(properties.getPrefix(), captchaCache);
        this.properties = properties;
    }


    @Override
    public ImgCaptcha create() {
        String id = genCaptchaId();
        Captcha captcha = switch (properties.getType()) {
            case ARITHMETIC -> new ArithmeticCaptcha(
                    properties.getWidth(),
                    properties.getHeight(),
                    properties.getLength(),
                    properties.getFont()
            );
            case CHINESE -> new ChineseCaptcha(
                    properties.getWidth(),
                    properties.getHeight(),
                    properties.getLength()
            );
            case CHINESE_GIF -> new ChineseGifCaptcha(
                    properties.getWidth(),
                    properties.getHeight(),
                    properties.getLength()
            );
            case GIF -> new GifCaptcha(
                    properties.getWidth(),
                    properties.getHeight(),
                    properties.getLength()
            );
            case SPEC -> new SpecCaptcha(
                    properties.getWidth(),
                    properties.getHeight(),
                    properties.getLength()
            );
        };
        ImgCaptcha imgCaptcha = ImgCaptcha.of(id, captcha.text(), captcha.toBase64(), properties.getTimeout());
        captchaCache().set(properties.getPrefix(), id, imgCaptcha.getCacheData());
        log.debug("生成验证码：{}", imgCaptcha.getCacheData());
        return imgCaptcha;
    }

    @Override
    public void validate(String id, String code) {
        if (!properties.isValidate()) {
            log.warn("验证码校验已关闭");
            captchaCache().delete(properties.getPrefix(), id);
            return;
        }
        super.validate(id, code);
    }
}
