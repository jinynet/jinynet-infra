package cn.jinynet.starter.mail.autoconfigure;

import cn.jinynet.starter.mail.core.EmailConfigService;
import cn.jinynet.starter.mail.core.EmailPropertiesService;
import cn.jinynet.starter.mail.core.EmailSendService;
import cn.jinynet.starter.mail.types.properties.EmailConfigProperties;
import cn.jinynet.starter.mail.types.properties.EmailProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;


/**
 * 邮件服务自动配置
 *
 * @author jinty
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({EmailProperties.class})
public class EmailAutoConfiguration {

    /**
     * 配置模式为属性文件时使用
     */
    @Bean
    @ConditionalOnMissingBean
    public EmailConfigService emailConfigService(EmailProperties emailProperties) {
        log.debug("使用邮件配置属性文件{}，启用环境：{}", EmailProperties.class, emailProperties.env());
        return new EmailPropertiesService(emailProperties);
    }

    /**
     * 配置邮件发送器
     */
    @Bean
    @ConditionalOnMissingBean
    public JavaMailSender mailSender(EmailConfigService emailConfigService) {
        log.debug("默认的邮件发送器{}", JavaMailSender.class);
        EmailConfigProperties config = emailConfigService.findByIsDefaultTrue().orElseThrow(() ->
                new RuntimeException("未找到默认的邮件配置！"));
        // 初始化 JavaMailSenderImpl
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        configMailSender(mailSender, config);
        return mailSender;
    }

    /**
     * 配置邮件发送服务（包装JavaMailSender，简化api）
     */
    @Bean
    @ConditionalOnMissingBean
    public EmailSendService emailSendService(JavaMailSender javaMailSender, EmailConfigService emailConfigService) {
        log.debug("邮件发送服务{}", EmailSendService.class);
        return new EmailSendService(emailConfigService, javaMailSender);
    }

    /**
     * 配置邮件发送器
     *
     * @param mailSender 邮件发送器
     * @param config     邮件配置
     */
    public static void configMailSender(JavaMailSenderImpl mailSender, EmailConfigProperties config) {
        mailSender.setHost(config.host());
        mailSender.setPort(config.port());
        mailSender.setUsername(config.username());
        mailSender.setPassword(config.password());
        mailSender.setDefaultEncoding(config.encoding());
        mailSender.setProtocol(config.protocol());

        // 配置 SSL 等属性
        Properties props = mailSender.getJavaMailProperties();
        if ("smtp".equalsIgnoreCase(config.protocol())) {
            props.put("mail.smtp.auth", config.auth()); // 开启认证
            props.put("mail.smtp.ssl.enable", config.ssl()); // 是否SSL
            props.put("mail.debug", config.debug()); // 关闭调试（生产环境推荐）
        }
    }
}
