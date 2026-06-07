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
import org.springframework.data.redis.core.RedisTemplate;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({EasyCaptchaProperties.class, EmailCaptchaProperties.class, SliderCaptchaProperties.class})
public class CaptchaAutoConfiguration {

    /**
     * 当存在{@link RedisTemplate}时配置默认的验证码缓存服务
     */
    @Bean
    @ConditionalOnMissingBean
    public CaptchaCache captchaCache(RedisTemplate<String, CaptchaMetadata> redisTemplate) {
        log.debug("默认的验证码缓存{}", CaptchaRedisCache.class);
        return new CaptchaRedisCache(redisTemplate);
    }


    /**
     * 当存在{@link CaptchaCache}时配置默认图形验证码服务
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
     * 当存在{@link CaptchaCache}时配置邮件验证码服务
     */
    @Bean
    @ConditionalOnBean(CaptchaCache.class)
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".email-captcha", value = "enable", matchIfMissing = true)
    public EmailCaptchaService emailCaptchaService(EmailCaptchaProperties properties, CaptchaCache captchaCache,
                                                   EmailCaptchaLimitCache emailCaptchaLimitCache
    ) {
        log.debug("默认的邮件验证码服务{}，开启验证{}", EmailCaptchaService.class, properties.isValidate());
        return new EmailCaptchaService(properties, captchaCache, emailCaptchaLimitCache);
    }

    /**
     * 当存在{@link RedisTemplate}时配置邮件验证码限制缓存服务
     */
    @Bean
    @ConditionalOnBean(RedisTemplate.class)
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".email-captcha", value = "enable", matchIfMissing = true)
    public EmailCaptchaLimitCache emailCaptchaLimitCache(EmailCaptchaProperties properties,
                                                         RedisTemplate<String, EmailCaptchaLimitMetadata> redisTemplate) {
        log.debug("默认的邮件验证码限流缓存{}", EmailCaptchaLimitCache.class);
        return new EmailCaptchaLimitCache(properties, redisTemplate);
    }

    @Bean
    @ConditionalOnBean(CaptchaCache.class)
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(prefix = CONF_PREFIX + ".slider-captcha", value = "enable", matchIfMissing = true)
    public AbstractSliderCaptchaService sliderCaptchaService(SliderCaptchaProperties properties, CaptchaCache captchaCache) {
        log.debug("默认的滑块验证码服务{}", SimpleSliderCaptchaService.class);
        return new SimpleSliderCaptchaService(properties, captchaCache);
    }
}
