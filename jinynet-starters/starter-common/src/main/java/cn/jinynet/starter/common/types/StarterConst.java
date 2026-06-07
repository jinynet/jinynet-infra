package cn.jinynet.starter.common.types;

/**
 * Starter 通用常量
 *
 * <h3>配置前缀规范</h3>
 * 所有 Starter 配置统一使用 <b>{@value #CONF_PREFIX}</b> 作为根前缀，子模块按功能划分：
 *
 * <table border="1">
 *   <tr><th>前缀</th><th>Starter</th><th>说明</th></tr>
 *   <tr><td>{@code jinynet.cors}</td><td>starter-web</td><td>CORS 跨域配置</td></tr>
 *   <tr><td>{@code jinynet.xss}</td><td>starter-web</td><td>XSS 防护配置</td></tr>
 *   <tr><td>{@code jinynet.csrf}</td><td>starter-web</td><td>CSRF 防护配置</td></tr>
 *   <tr><td>{@code jinynet.security-headers}</td><td>starter-web</td><td>安全头配置</td></tr>
 *   <tr><td>{@code jinynet.security}</td><td>starter-security</td><td>安全加密配置</td></tr>
 *   <tr><td>{@code jinynet.cache}</td><td>starter-cache</td><td>缓存配置</td></tr>
 *   <tr><td>{@code jinynet.captcha}</td><td>starter-captcha</td><td>验证码配置</td></tr>
 *   <tr><td>{@code jinynet.mail}</td><td>starter-mail</td><td>邮件配置</td></tr>
 *   <tr><td>{@code jinynet.sms}</td><td>starter-sms</td><td>短信配置</td></tr>
 *   <tr><td>{@code jinynet.log}</td><td>starter-log</td><td>日志配置</td></tr>
 *   <tr><td>{@code jinynet.mq}</td><td>starter-mq</td><td>消息队列配置</td></tr>
 * </table>
 *
 * @author jinty
 * @since 1.0
 */
public interface StarterConst {

    /**
     * 全局配置前缀
     */
    String CONF_PREFIX = "jinynet";
}
