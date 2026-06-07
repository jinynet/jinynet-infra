package cn.jinynet.starter.captcha.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 基于本地Caffeine的缓存实现
 *
 * @author jinty
 * @since 1.0
 */
public class CaffeineCaptchaCache implements CaptchaCache {

    private final Cache<String, CaptchaMetadata> cache;

    public CaffeineCaptchaCache() {
        this.cache = Caffeine.newBuilder()
                .maximumSize(10000)
                // 必须配置 Expiry 才能开启可变过期
                .expireAfter(new Expiry<String, CaptchaMetadata>() {
                    @Override
                    public long expireAfterCreate(@NonNull String key, @NonNull CaptchaMetadata value, long currentTime) {
                        // 默认：如果 put 时不指定，就用这个（比如 5 分钟）
                        return TimeUnit.MINUTES.toNanos(5);
                    }

                    @Override
                    public long expireAfterUpdate(@NonNull String key, @NonNull CaptchaMetadata value, long currentTime, long currentDuration) {
                        return currentDuration; // 更新沿用原 TTL
                    }

                    @Override
                    public long expireAfterRead(@NonNull String key, @NonNull CaptchaMetadata value, long currentTime, long currentDuration) {
                        return currentDuration; // 读取不续命
                    }
                })
                .build();
    }

    private static final String SPLIT = ":";

    private String getKey(String prefix, String id) {
        return Objects.toString(prefix, "") + SPLIT + id;
    }

    @Override
    public void set(String prefix, String id, CaptchaMetadata captcha) {
        cache.policy().expireVariably().ifPresent(policy -> {
            policy.put(getKey(prefix, id), captcha, captcha.getExpires(), TimeUnit.SECONDS);
        });
    }

    @Override
    public CaptchaMetadata get(String prefix, String id) {
        return cache.get(getKey(prefix, id), cache::getIfPresent);
    }

    @Override
    public void delete(String prefix, String id) {
        cache.invalidate(getKey(prefix, id));
    }
}
