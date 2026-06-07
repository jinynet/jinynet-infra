package cn.jinynet.starter.captcha.types.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * 邮件验证码属性
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".email-captcha")
public class EmailCaptchaProperties {
    /**
     * 是否启用
     */
    private boolean enable = true;
    /**
     * 是否开启校验
     */
    private boolean validate = true;

    /**
     * 验证码长度
     */
    private int length = 4;

    /**
     * 缓存key前缀
     */
    private String prefix = "email-captcha";

    /**
     * 验证码过期时间，单位秒
     */
    private int timeout = 300;

    /**
     * 验证码发送间隔，单位秒，-1表示不限制
     */
    private int interval = 60;

    /**
     * 获取验证码长度
     *
     * @return 验证码长度
     */
    public int getLength() {
        return length > 0 ? length : 4;
    }
}
