package cn.jinynet.starter.captcha.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 验证码缓存实现
 */
@RequiredArgsConstructor
public class RedisCaptchaCache implements CaptchaCache {

    private static final String SPLIT = ":";

    private final RedisTemplate<String, CaptchaMetadata> redisTemplate;

    private String getKey(String prefix, String id) {
        return prefix + SPLIT + id;
    }

    @Override
    public void set(String prefix, String id, CaptchaMetadata captcha) {
        redisTemplate.opsForValue().set(getKey(prefix, id), captcha,  captcha.getExpires(), TimeUnit.SECONDS);
    }

    @Override
    public CaptchaMetadata get(String prefix, String id) {
        return redisTemplate.opsForValue().get(getKey(prefix, id));
    }

    @Override
    public void delete(String prefix, String id) {
        redisTemplate.delete(getKey(prefix, id));
    }
}
