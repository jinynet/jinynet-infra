package cn.jinynet.starter.captcha.types.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * 滑块验证码属性
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".slider-captcha")
public class SliderCaptchaProperties {
    /**
     * 是否启用
     */
    private boolean enable = true;
    /**
     * 是否开启验证
     */
    private boolean validate = true;
    /**
     * 缓存key前缀
     */
    private String prefix = "slider-captcha";

    /**
     * 验证码过期时间，单位秒
     */
    private long timeout = 180;
}
