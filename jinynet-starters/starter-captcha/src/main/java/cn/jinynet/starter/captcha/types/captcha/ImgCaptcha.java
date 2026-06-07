package cn.jinynet.starter.captcha.types.captcha;

import cn.jinynet.starter.captcha.cache.CaptchaMetadata;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 图片验证码
 */
@EqualsAndHashCode(callSuper = true)
public class ImgCaptcha extends AbstractCaptcha implements Serializable {

    /**
     * 验证码图片
     */
    @Getter
    @Setter
    private String img;

    public ImgCaptcha(CaptchaMetadata cacheData, String img) {
        super(cacheData);
        this.img = img;
    }

    /**
     * 创建图片验证码（不依赖 EasyCaptcha 具体类型）
     *
     * @param id      验证码id
     * @param text    验证码文本
     * @param base64  验证码图片 Base64
     * @param expires 过期时间戳（秒）
     * @return 图片验证码
     */
    public static ImgCaptcha of(String id, String text, String base64, long expires) {
        CaptchaMetadata captchaMetadata = CaptchaMetadata.of(id, text, expires);
        return new ImgCaptcha(captchaMetadata, base64);
    }
}
