package cn.jinynet.starter.web.autoconfigure;

import cn.jinynet.starter.web.filter.CorsFilter;
import cn.jinynet.starter.web.filter.CsrfFilter;
import cn.jinynet.starter.web.filter.SecurityHeadersFilter;
import cn.jinynet.starter.web.filter.XssFilter;
import cn.jinynet.starter.web.handler.GlobalExceptionHandler;
import cn.jinynet.starter.web.handler.SemicolonToArrayConverter;
import cn.jinynet.starter.web.resolver.CryptArgResolver;
import cn.jinynet.starter.web.types.properties.CorsProperties;
import cn.jinynet.starter.web.types.properties.CsrfProperties;
import cn.jinynet.starter.web.types.properties.SecurityHeadersProperties;
import cn.jinynet.starter.web.types.properties.XssProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * Web基础自动配置
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({CorsProperties.class, CsrfProperties.class, XssProperties.class, SecurityHeadersProperties.class})
@Import(WebConfig.class)
public class WebBaseAutoConfiguration {

    /**
     * 配置全局异常处理器
     */
    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        log.debug("全局异常处理器");
        return new GlobalExceptionHandler();
    }

    /**
     * 配置参数转换器
     */
    @Bean
    @ConditionalOnMissingBean
    public SemicolonToArrayConverter semicolonToArrayConverter() {
        return new SemicolonToArrayConverter();
    }

    /**
     * 配置参数转换器
     */
    @Bean
    @ConditionalOnMissingBean
    public CryptArgResolver cryptArgResolver() {
        return new CryptArgResolver();
    }

    /**
     * 安全头过滤器自动配置（优先级最高）
     */
    @Bean
    @ConditionalOnMissingBean(SecurityHeadersFilter.class)
    @ConditionalOnProperty(prefix = CONF_PREFIX + ".security-headers", name = "enable", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<SecurityHeadersFilter> securityHeadersFilter(SecurityHeadersProperties properties) {
        log.debug("默认的安全头过滤器");
        FilterRegistrationBean<SecurityHeadersFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new SecurityHeadersFilter(properties));
        registrationBean.setOrder(0);  // 最高优先级，确保安全头最先设置
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

    /**
     * XSS过滤器自动配置
     */
    @Bean
    @ConditionalOnMissingBean(XssFilter.class)
    @ConditionalOnProperty(prefix = CONF_PREFIX + ".xss", name = "enable", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<XssFilter> xssFilter(XssProperties properties) {
        log.debug("默认的XSS过滤器");
        FilterRegistrationBean<XssFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new XssFilter(properties));
        registrationBean.setOrder(1);
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

    /**
     * CORS过滤器自动配置
     */
    @Bean
    @ConditionalOnMissingBean(CorsFilter.class)
    @ConditionalOnProperty(prefix = CONF_PREFIX + ".cors", name = "enable", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<CorsFilter> corsFilter(CorsProperties properties) {
        log.debug("默认的CORS过滤器");
        FilterRegistrationBean<CorsFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new CorsFilter(properties));
        registrationBean.setOrder(3);
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

    /**
     * CSRF过滤器自动配置
     */
    @Bean
    @ConditionalOnMissingBean(CsrfFilter.class)
    @ConditionalOnProperty(prefix = CONF_PREFIX + ".csrf", name = "enable", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<CsrfFilter> csrfFilter(CsrfProperties properties) {
        log.debug("默认的CSRF过滤器");
        FilterRegistrationBean<CsrfFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new CsrfFilter(properties));
        registrationBean.setOrder(4);
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }
}
