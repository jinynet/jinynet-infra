package cn.jinynet.starter.mail.core;

import cn.jinynet.starter.mail.autoconfigure.EmailAutoConfiguration;
import cn.jinynet.starter.mail.event.EmailConfigChangeEvent;
import cn.jinynet.starter.mail.types.properties.EmailConfigProperties;
import cn.jinynet.starter.mail.utils.TemplateUtils;
import cn.jinynet.starter.common.types.exception.SysException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.util.Map;

import static cn.jinynet.starter.common.types.exception.SysCode.START_CHECK;

/**
 * 邮件发送服务
 *
 * @author jinty
 */
@Slf4j
public class EmailSendService {
    private final JavaMailSender mailSender;
    private final EmailConfigService emailConfigService;
    private EmailConfigProperties configProperties;

    public EmailSendService(EmailConfigService emailConfigService, JavaMailSender mailSender) {
        this.mailSender = mailSender;
        this.emailConfigService = emailConfigService;
        configProperties = emailConfigService.findByIsDefaultTrue().orElseThrow(() ->
                new SysException(START_CHECK, "未找到默认的邮件配置！"));
    }

    /**
     * 发送邮件
     *
     * @param to      收件人
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param isHtml  是否是HTML格式
     */
    public void send(String to, String subject, String content, boolean isHtml) {
        if ("dev".equals(configProperties.env())) {
            log.warn("[邮件发送env: dev]{}, {}, {}", to, subject, content);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(configProperties.username());
            helper.setTo(to.split(",")); // 多收件人用逗号分隔
            helper.setSubject(subject);
            helper.setText(content, isHtml); // false = 纯文本

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("邮件发送失败：" + e.getMessage(), e);
        }

    }

    /**
     * 发送简单文本邮件
     *
     * @param to          收件人
     * @param subject     邮件主题
     * @param textContent 邮件内容
     */
    public void sendText(String to, String subject, String textContent) {
        send(to, subject, textContent, false);
    }

    /**
     * 发送HTML格式邮件
     *
     * @param to          收件人，多收件人用逗号分隔
     * @param subject     邮件主题
     * @param htmlContent html内容
     *
     */
    public void sendHtml(String to, String subject, String htmlContent) {
        send(to, subject, htmlContent, true);
    }

    /**
     * 发送HTML模板邮件
     *
     * @param to             收件人
     * @param subject        邮件主题
     * @param templatePath   模板名称
     * @param templateParams 模板参数
     */
    public void sendHtmlTemplate(String to, String subject, String templatePath, Map<String, Object> templateParams) {
        sendHtml(to, subject, TemplateUtils.render(templatePath, templateParams));
    }

    @EventListener(value = EmailConfigChangeEvent.class)
    public void onEmailConfigChange(EmailConfigChangeEvent event) {
        this.configProperties = emailConfigService.findByIsDefaultTrue().orElseThrow(() ->
                new RuntimeException("未找到默认的邮件配置！"));
        if (mailSender instanceof JavaMailSenderImpl mailSenderImpl) {
            EmailAutoConfiguration.configMailSender(mailSenderImpl, configProperties);
        }
        log.debug("[邮件配置] 邮件配置已更新！");
    }
}