package cn.jinynet.starter.captcha.types.properties;

import cn.jinynet.starter.captcha.types.captcha.EasyCaptchaType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.awt.*;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * 验证码配置
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".easy-captcha")
public class EasyCaptchaProperties {
    /**
     * 是否启用
     */
    private boolean enable = true;
    /**
     * 是否开启验证
     */
    private boolean validate = false;

    /**
     * 缓存前缀
     */
    private String prefix = "img-captcha";

    /**
     * 验证码字符长度
     */
    private int length = 4;

    /**
     * 验证码过期时间，单位秒
     */
    private long timeout = 180;
    /**
     * 验证码类型
     */
    private EasyCaptchaType type = EasyCaptchaType.ARITHMETIC;
    /**
     * 验证码宽度
     */
    private int width = 130;
    /**
     * 验证码高度
     */
    private int height = 48;

    /**
     * 字体
     */
    private Font font;

    /**
     * 获取验证码字符长度
     *
     * @return 字符长度
     */
    public int getLength() {
        return length > 0 ? length : 4;
    }

}
