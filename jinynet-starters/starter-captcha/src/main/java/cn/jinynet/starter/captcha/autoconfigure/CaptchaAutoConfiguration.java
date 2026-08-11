package cn.jinynet.starter.captcha.autoconfigure;

import cn.jinynet.starter.captcha.cache.*;
import cn.jinynet.starter.captcha.core.*;
import cn.jinynet.starter.captcha.types.properties.EasyCaptchaProperties;
import cn.jinynet.starter.captcha.types.properties.EmailCaptchaProperties;
import cn.jinynet.starter.captcha.types.properties.SliderCaptchaProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({EasyCaptchaProperties.class, EmailCaptchaProperties.class, SliderCaptchaProperties.class})
public class CaptchaAutoConfiguration {

    /**
     * 配置默认的验证码缓存服务
     */
    @Bean
    @ConditionalOnMissingBean(CaptchaCache.class)
    public CaptchaCache caffeineCaptchaCache() {
        log.debug("使用Caffeine本地缓存作为验证码缓存");
        return new CaffeineCaptchaCache();
    }

    /**
     * Redis 相关配置，仅当 RedisTemplate 类存在时生效
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.data.redis.core.RedisTemplate")
    static class RedisCaptchaConfiguration {

        /**
         * 当存在 Redis 时，使用 Redis 作为验证码缓存
         */
        @Bean
        @ConditionalOnBean(name = "redisTemplate")
        @ConditionalOnMissingBean(CaptchaCache.class)
        public CaptchaCache redisCaptchaCache(org.springframework.data.redis.core.RedisTemplate<String, Object> redisTemplate) {
            log.debug("使用Redis作为验证码缓存");
            @SuppressWarnings("unchecked")
            org.springframework.data.redis.core.RedisTemplate<String, CaptchaMetadata> metadataTemplate =
                    (org.springframework.data.redis.core.RedisTemplate<String, CaptchaMetadata>) (org.springframework.data.redis.core.RedisTemplate<?, ?>) redisTemplate;
            return new RedisCaptchaCache(metadataTemplate);
        }

        /**
         * 启动邮件验证码且配置了缓存时配置默认邮件验证码限流缓存
         */
        @Bean
        @ConditionalOnBean(value = CaptchaCache.class, name = "redisCaptchaCache")
        @ConditionalOnMissingBean(EmailCaptchaLimitCache.class)
        @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".email-captcha", value = "enable", matchIfMissing = true)
        public EmailCaptchaLimitCache emailCaptchaLimitRedisCache(EmailCaptchaProperties properties, org.springframework.data.redis.core.RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate) {
            log.debug("默认的邮件验证码限流缓存{}", EmailCaptchaLimitRedisCache.class);
            return new EmailCaptchaLimitRedisCache(properties, redisTemplate);
        }
    }


    /**
     * 启动图形验证码且配置了缓存时配置默认图形验证码服务
     */
    @Bean
    @ConditionalOnBean(CaptchaCache.class)
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "com.wf.captcha.base.Captcha")
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".easy-captcha", value = "enable", matchIfMissing = true)
    public AbstractImgCaptchaService imgCaptchaService(EasyCaptchaProperties properties, CaptchaCache captchaCache) {
        log.debug("默认的图形验证码服务{}，开启验证{}", EasyImgCaptchaService.class, properties.isValidate());
        return new EasyImgCaptchaService(properties, captchaCache);
    }

    /**
     * 启动滑块验证码且配置了缓存时配置默认滑块验证码服务
     */
    @Bean
    @ConditionalOnBean(CaptchaCache.class)
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".slider-captcha", value = "enable", matchIfMissing = true)
    public AbstractSliderCaptchaService sliderCaptchaService(SliderCaptchaProperties properties, CaptchaCache captchaCache) {
        log.debug("默认的滑块验证码服务{}", SimpleSliderCaptchaService.class);
        return new SimpleSliderCaptchaService(properties, captchaCache);
    }

    /**
     * 启动邮件验证码且配置了缓存时配置默认邮件验证码限流缓存
     */
    @Bean
    @ConditionalOnBean(value = CaptchaCache.class, name = "caffeineCaptchaCache")
    @ConditionalOnMissingBean(EmailCaptchaLimitCache.class)
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".email-captcha", value = "enable", matchIfMissing = true)
    public EmailCaptchaLimitCache emailCaptchaLimitCaffeineCache(EmailCaptchaProperties properties) {
        log.debug("使用Caffeine作为邮件验证码限流缓存");
        return new EmailCaptchaLimitCaffeineCache(properties);
    }

    /**
     * 启动邮件验证码且配置了缓存时配置默认邮件验证码服务
     */
    @Bean
    @ConditionalOnBean({CaptchaCache.class, EmailCaptchaLimitCache.class})
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".email-captcha", value = "enable", matchIfMissing = true)
    public EmailCaptchaService emailCaptchaService(EmailCaptchaProperties properties,
                                                   CaptchaCache captchaCache,
                                                   EmailCaptchaLimitCache emailCaptchaLimitCache) {
        log.debug("默认的邮件验证码服务{}，开启验证{}", EmailCaptchaService.class, properties.isValidate());
        return new EmailCaptchaService(properties, captchaCache, emailCaptchaLimitCache);
    }


}
