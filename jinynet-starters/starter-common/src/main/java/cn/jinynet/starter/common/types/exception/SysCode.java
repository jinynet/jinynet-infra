package cn.jinynet.starter.common.types.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Jinynet 系统级状态码
 * <p>
 * 与 HTTP 语义对齐，表示系统层面的错误（非业务逻辑错误）。
 * 业务逻辑错误请使用 {@link BizCode} 及各模块自定义的 BizCode 枚举。
 *
 * <h3>码值规范</h3>
 * <table border="1">
 *   <tr><th>码值</th><th>HTTP 对齐</th><th>说明</th></tr>
 *   <tr><td>400</td><td>400 Bad Request</td><td>请求参数错误</td></tr>
 *   <tr><td>401</td><td>401 Unauthorized</td><td>未认证</td></tr>
 *   <tr><td>403</td><td>403 Forbidden</td><td>权限不足</td></tr>
 *   <tr><td>404</td><td>404 Not Found</td><td>资源不存在</td></tr>
 *   <tr><td>405</td><td>405 Method Not Allowed</td><td>请求方法不支持</td></tr>
 *   <tr><td>500</td><td>500 Internal Server Error</td><td>系统内部错误</td></tr>
 * </table>
 *
 * @author jinty
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum SysCode {
    /// ========== 启动检查异常 ==========
    /**
     * 系统启动检查异常（如配置缺失、依赖服务不可达）
     */
    START_CHECK(100, "系统启动检查异常"),

    /// ========== 客户端错误（HTTP 4xx 对齐） ==========
    /**
     * 请求参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未认证
     */
    UNAUTHORIZED(401, "用户未登录或登录过期"),

    /**
     * 权限不足
     */
    FORBIDDEN(403, "权限不足，无法执行操作"),

    /**
     * 请求资源不存在
     */
    NOT_FOUND(404, "请求资源不存在"),

    /**
     * 请求方式错误
     */
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),

    /// ========== 服务端错误 ==========
    /**
     * 服务器内部错误
     */
    SERVER_ERROR(500, "服务器内部错误，请稍后再试"),

    /**
     * 服务未找到
     */
    SERVICE_NOT_FOUND(503, "服务未找到");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 提示信息
     */
    private final String msg;
}
