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

    public EmailConfigMode getMode() {
        return mode;
    }

    public void setMode(EmailConfigMode mode) {
        this.mode = mode;
    }

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isSsl() {
        return ssl;
    }

    public void setSsl(boolean ssl) {
        this.ssl = ssl;
    }

    public boolean isAuth() {
        return auth;
    }

    public void setAuth(boolean auth) {
        this.auth = auth;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }
}