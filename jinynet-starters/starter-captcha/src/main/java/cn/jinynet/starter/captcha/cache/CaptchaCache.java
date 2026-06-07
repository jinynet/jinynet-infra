package cn.jinynet.starter.captcha.cache;

/**
 * 验证码缓存接口
 */
public interface CaptchaCache {
    /**
     * 存储验证码
     *
     */
    void set(String prefix, String id, CaptchaMetadata captcha);
    /**
     * 获取验证码
     */
    CaptchaMetadata get(String prefix, String id);
    /**
     * 删除验证码
     */
    void delete(String prefix, String id);
}
