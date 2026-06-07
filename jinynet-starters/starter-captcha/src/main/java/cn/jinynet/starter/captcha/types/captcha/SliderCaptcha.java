package cn.jinynet.starter.captcha.types.captcha;

import cn.jinynet.starter.captcha.cache.CaptchaMetadata;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 滑动验证码
 *
 * @author jinty
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SliderCaptcha extends AbstractCaptcha {

    /**
     * 背景图片
     */
    private String background;
    /**
     * 滑块图片
     */
    private String slider;
    /**
     * 滑块位置（垂直）
     */
    private int y;
    /**
     * 滑块宽度
     */
    private int sliderWidth;
    /**
     * 滑块高度
     */
    private int sliderHeight;

    public SliderCaptcha(CaptchaMetadata cacheData, String background, String slider, int y, int sliderWidth, int sliderHeight) {
        super(cacheData);
        this.background = background;
        this.slider = slider;
        this.y = y;
        this.sliderWidth = sliderWidth;
        this.sliderHeight = sliderHeight;
    }

    public static SliderCaptcha of(String id, String background, String slider, int x, int y, int sliderWidth, int sliderHeight, long expires) {
        CaptchaMetadata captchaMetadata = CaptchaMetadata.of(id, String.valueOf(x), expires);
        return new SliderCaptcha(captchaMetadata, background, slider, y, sliderWidth, sliderHeight);
    }
}
