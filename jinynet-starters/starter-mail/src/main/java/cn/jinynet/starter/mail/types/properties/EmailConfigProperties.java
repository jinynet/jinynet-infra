package cn.jinynet.starter.mail.types.properties;

public interface EmailConfigProperties {

    /**
     * 环境（dev/test/prod）
     */
    String env();

    /**
     * 邮件服务器地址
     */
    String host();

    /**
     * 发送者邮箱账号
     */
    String username();

    /**
     * 授权码
     */
    String password();

    /**
     * 邮件协议（SMTP/POP/IMAP协议）
     */
    String protocol();

    /**
     * 端口号（SMTP协议默认25，SSL加密端口465，推荐用465）
     */
    int port();

    /**
     * 是否开启SSL加密
     */
    boolean ssl();

    /**
     * 是否开启认证
     */
    boolean auth();

    /**
     * 是否开启debug模式
     */
    boolean debug();

    /**
     * 编码格式
     */
    String encoding();
}
