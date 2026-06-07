package cn.jinynet.starter.captcha.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 邮件验证码限流缓存元素
 * <p>
 *
 * @author jinty
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailCaptchaLimitMetadata {

    /**
     * 业务标识，可以细分不同业务进行限制
     */
    private String biz;

    /**
     * 邮件地址
     */
    private String email;

    /**
     * 发送间隔（秒）
     */
    private long interval;

    /**
     * 上次发送时间戳（毫秒）
     */
    private long lastTime;

    /**
     * 过期时间戳（毫秒）
     */
    private long expireTime;
}
