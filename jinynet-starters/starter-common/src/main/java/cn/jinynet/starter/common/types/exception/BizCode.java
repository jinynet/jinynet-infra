package cn.jinynet.starter.common.types.exception;

/**
 * Jinynet 业务状态码
 * <p>
 * 所有业务模块共用的错误码，实现 {@link BizCode} 接口。
 *
 * <h3>错误码段位规范</h3>
 * <table border="1">
 *   <tr><th>段位</th><th>模块</th><th>范围</th><th>说明</th></tr>
 *   <tr><td>1xxxx</td><td>starter-*</td><td>10000-19999</td><td>框架基础设施业务错误</td></tr>
 *   <tr><td>2xxxx</td><td>预留</td><td>20000-29999</td><td>后续扩展</td></tr>
 *   <tr><td>3xxxx</td><td>预留</td><td>30000-39999</td><td>后续扩展</td></tr>
 *   <tr><td>4xxxx</td><td>预留</td><td>40000-49999</td><td>后续扩展</td></tr>
 *   <tr><td>5xxxx</td><td>CRMS 预留</td><td>50000-59999</td><td>会议管理业务</td></tr>
 *   <tr><td>6xxxx</td><td>PTech 预留</td><td>60000-69999</td><td>技术平台业务</td></tr>
 *   <tr><td>7xxxx-9xxxx</td><td>预留</td><td>70000-99999</td><td>后续业务系统</td></tr>
 * </table>
 *
 * <h3>框架基础设施业务划分</h3>
 * <table border="1">
 *     <tr><th>段位</th><th>模块</th><th>范围</th><th>说明</th></tr>
 *     <tr><td>100xx</td><td>starter-common</td><td>10000-10099</td><td>预留</td></tr>
 *     <tr><td>101xx</td><td>starter-cache</td><td>10100-10199</td><td>缓存业务错误</td></tr>
 *     <tr><td>102xx</td><td>starter-crypto</td><td>10200-10299</td><td>加密解密业务错误</td></tr>
 *     <tr><td>103xx</td><td>starter-captcha</td><td>10300-10399</td><td>验证码业务错误</td></tr>
 *     <tr><td>104xx</td><td>starter-rbac</td><td>10400-10499</td><td>认证授权业务错误</td></tr>
 *     <tr><td>105xx</td><td>starter-web</td><td>10500-10599</td><td>Web 业务错误</td></tr>
 *     <tr><td>106xx</td><td>starter-log</td><td>10600-10699</td><td>日志业务错误</td></tr>
 *     <tr><td>107xx</td><td>starter-mail</td><td>10700-10799</td><td>邮件业务错误</td></tr>
 *     <tr><td>108xx</td><td>starter-file</td><td>10800-10899</td><td>文件业务错误</td></tr>
 * </table>
 * @author jinty
 * @since 1.0
 */
public interface BizCode {

    Integer getCode();

    String getMsg();
}
