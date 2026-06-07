package cn.jinynet.starter.captcha.cache;

import cn.jinynet.starter.captcha.types.properties.EmailCaptchaProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 邮件验证码限流缓存
 *
 * @author jinty
 */
public class EmailCaptchaLimitCache {
    private static final String SPLIT = ":";
    private final EmailCaptchaProperties properties;

    private final RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate;

    /**
     * 构造函数
     *
     * @param properties    邮件验证码配置
     * @param redisTemplate redis模板
     */
    public EmailCaptchaLimitCache(EmailCaptchaProperties properties, RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取缓存key
     *
     * @param email 邮件地址
     * @return 缓存key
     */
    private String getKey(String email, String biz) {
        return properties.getPrefix() + SPLIT + email + StringUtils.defaultIfBlank(biz, "");
    }

    /**
     * 刷新限制缓存
     *
     * @param biz   业务标识
     * @param email 邮件地址
     */
    private void refresh(String email, String biz) {
        long expireMillSeconds = properties.getInterval() * 1000L;
        long expireTime = System.currentTimeMillis() + expireMillSeconds;
        EmailCaptchaLimitMetadata emailCaptchaLimitMetadata = EmailCaptchaLimitMetadata.builder()
                .biz(biz)
                .email(email)
                .interval(properties.getInterval())
                .lastTime(System.currentTimeMillis())
                .expireTime(expireTime)
                .build();
        String key = getKey(email, biz);
        redisTemplate.opsForValue().set(key, emailCaptchaLimitMetadata);
    }

    /**
     * 是否在发送间隔内
     *
     * @param email 邮件地址
     * @param biz   业务标识
     * @return true-是否在发送间隔内 false-不在发送间隔内将自动重置
     */
    public boolean isInterval(String email, String biz) {
        if (properties.getInterval() == -1) {
            return false;
        }
        String key = getKey(email, biz);
        // 邮件发送业务限制缓存
        EmailCaptchaLimitMetadata emailCaptchaLimitMetadata = redisTemplate.opsForValue().get(key);
        // 缓存不存在或者已过期 重置
        if (emailCaptchaLimitMetadata == null || emailCaptchaLimitMetadata.getExpireTime() <= System.currentTimeMillis()) {
            refresh(email, biz);
            return false;
        }
        return true;
    }
}
