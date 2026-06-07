package cn.jinynet.starter.mail.types.properties;


import cn.jinynet.starter.mail.types.EmailConfigMode;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;

import static cn.jinynet.starter.mail.types.EmailConst.EMAIL_CONF_PREFIX;

/**
 * 默认的邮件配置属性
 */
@Data
@Accessors(fluent = true)
@ConfigurationProperties(prefix = EMAIL_CONF_PREFIX)
public class EmailProperties implements EmailConfigProperties {

    /**
     * 配置模式
     */
    private EmailConfigMode mode = EmailConfigMode.PROPERTIES;

    /**
     * 环境（dev/test/prod）
     */
    private String env = "dev";

    /**
     * 邮件服务器地址
     */
    private String host;

    /**
     * 发送者邮箱账号
     */
    private String username;

    /**
     * 授权码
     */
    private String password;

    /**
     * 邮件协议（SMTP/POP/IMAP协议）
     */
    private String protocol;

    /**
     * 端口号（SMTP协议默认25，SSL加密端口465，推荐用465）
     */
    private int port;

    /**
     * 是否开启SSL加密
     */
    private boolean ssl;

    /**
     * 是否开启认证
     */
    private boolean auth;

    /**
     * 是否开启debug模式
     */
    private boolean debug;

    /**
     * 编码格式
     */
    private String encoding = StandardCharsets.UTF_8.name();

}