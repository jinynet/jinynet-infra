package cn.jinynet.starter.captcha.cache;

import cn.jinynet.starter.captcha.types.properties.EmailCaptchaProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 邮件验证码限流缓存实现
 *
 * @author jinty
 * @since 1.0
 */
public class EmailCaptchaLimitCaffeineCache implements EmailCaptchaLimitCache {
    private static final String SPLIT = ":";
    private final EmailCaptchaProperties properties;

    private final Cache<String, EmailCaptchaLimitMetadata> cache;

    public EmailCaptchaLimitCaffeineCache(EmailCaptchaProperties properties) {
        this.properties = properties;
        this.cache = Caffeine.newBuilder()
                .maximumSize(10000)
                .build();
    }

    public String genKey(String email, String biz) {
        return properties.getPrefix() + SPLIT + email + SPLIT + StringUtils.defaultIfBlank(biz, "");
    }


    @Override
    public boolean isInterval(String email, String biz) {
        if (properties.getInterval() == -1) {
            return false;
        }
        String key = genKey(email, biz);
        // 邮件发送业务限制缓存
        EmailCaptchaLimitMetadata emailCaptchaLimitMetadata = cache.getIfPresent(key);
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
        String key = genKey(email, biz);
        cache.policy().expireVariably().ifPresent(policy -> {
            policy.put(key, emailCaptchaLimitMetadata, properties.getInterval(), TimeUnit.SECONDS);
        });
    }
}
