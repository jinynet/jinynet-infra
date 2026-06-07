package cn.jinynet.starter.captcha.cache;

import cn.jinynet.starter.captcha.types.properties.EmailCaptchaProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 邮件验证码限流缓存
 *
 * @author jinty
 */
public class EmailCaptchaLimitRedisCache implements EmailCaptchaLimitCache {
    private final EmailCaptchaProperties properties;

    private final RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate;

    /**
     * 构造函数
     *
     * @param properties    邮件验证码配置
     * @param redisTemplate redis模板
     */
    public EmailCaptchaLimitRedisCache(EmailCaptchaProperties properties, RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
    }

    public String getKey(String email, String biz) {
        return properties.getPrefix() + SPLIT + email + SPLIT + StringUtils.defaultIfBlank(biz, "");
    }


    @Override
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


    @Override
    public void refresh(String email, String biz) {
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
        redisTemplate.opsForValue().set(key, emailCaptchaLimitMetadata, properties.getInterval(), TimeUnit.SECONDS);
    }
}
