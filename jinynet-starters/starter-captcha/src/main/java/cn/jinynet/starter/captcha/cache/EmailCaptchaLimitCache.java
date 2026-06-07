package cn.jinynet.starter.captcha.cache;

/**
 * 邮件验证码限流缓存
 *
 * @author jinty
 * @since 1.0
 */
public interface EmailCaptchaLimitCache {
    /**
     * 缓存key分隔符
     */
    String SPLIT = ":";

    /**
     * 是否在发送间隔内
     *
     * @param email 邮件地址
     * @param biz   业务标识
     * @return true-是否在发送间隔内 false-不在发送间隔内将自动重置
     */
    boolean isInterval(String email, String biz);

    /**
     * 刷新限制缓存
     *
     * @param biz   业务标识
     * @param email 邮件地址
     */
    void refresh(String email, String biz);
}
