package cn.jinynet.starter.rbac.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import cn.jinynet.starter.common.types.exception.BaseBizCode;
import cn.jinynet.starter.common.types.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Sa-Token 统一异常处理器
 * <p>
 * 将 Sa-Token 框架的各类认证/授权异常转换为项目统一的 {@link Result} 响应格式。
 * 业务模块无需重复定义，由 starter-rbac 自动装配。
 *
 * <h3>处理的异常</h3>
 * <ul>
 *   <li>{@link NotLoginException} — 未登录 / Token 失效 / 被踢下线</li>
 *   <li>{@link NotPermissionException} — 无接口权限</li>
 *   <li>{@link NotRoleException} — 角色不匹配</li>
 *   <li>{@link SaTokenException} — 其他认证异常</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@RestControllerAdvice
public class SaTokenExceptionHandler {

    /**
     * 处理未登录异常
     */
    @ExceptionHandler(value = NotLoginException.class)
    @ResponseStatus(code = HttpStatus.UNAUTHORIZED)
    public Result<Void> handleNotLoginException(NotLoginException e) {
        log.warn("Token 失效或未登录：{}", e.getMessage());
        String message = switch (e.getType()) {
            case NotLoginException.NOT_TOKEN -> "未提供 token";
            case NotLoginException.INVALID_TOKEN -> "token 无效";
            case NotLoginException.TOKEN_TIMEOUT -> "token 已过期";
            case NotLoginException.BE_REPLACED -> "token 已被顶下线";
            case NotLoginException.KICK_OUT -> "token 已被踢下线";
            default -> "未登录或登录已失效，请重新登录";
        };
        return Result.fail(BaseBizCode.LOGIN_EXPIRED, message);
    }

    /**
     * 处理无权限异常
     */
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    @ExceptionHandler(value = NotPermissionException.class)
    public Result<Void> handleNotPermissionException(NotPermissionException e) {
        log.warn("无权限访问：{}", e.getMessage());
        return Result.fail(BaseBizCode.NO_DATA_AUTH, "无权限访问");
    }

    /**
     * 处理角色异常
     */
    @ExceptionHandler(value = NotRoleException.class)
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    public Result<Void> handleNotRoleException(NotRoleException e) {
        log.warn("角色校验失败：{}", e.getMessage());
        return Result.fail(BaseBizCode.NO_DATA_AUTH, "角色校验失败");
    }

    /**
     * 处理其他 Sa-Token 异常
     */
    @ExceptionHandler(value = SaTokenException.class)
    @ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleSaTokenException(SaTokenException e) {
        log.error("Sa-Token 异常：{}", e.getMessage(), e);
        return Result.fail(BaseBizCode.FAIL, "认证异常");
    }
}
