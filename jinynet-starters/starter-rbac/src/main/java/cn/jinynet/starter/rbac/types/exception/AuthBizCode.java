package cn.jinynet.starter.rbac.types.exception;

import cn.jinynet.starter.common.types.exception.BizCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 认证授权错误码
 * <p>
 * 段位范围：<b>10400-10499</b>（参见 {@link cn.jinynet.starter.common.types.exception.BizCode} 段位规范）
 *
 * @author jinty
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public enum AuthBizCode implements BizCode {

    /**
     * 不支持的登录方式
     */
    NOT_SUPPORT(10400, "不支持的认证方式"),

    /**
     * 密码错误
     */
    PASSWD_ERROR(10401, "账号密码错误"),

    /**
     * 密码错误次数已达上限
     */
    PASSWD_ERROR_LIMIT(10402, "密码错误次数已达上限，请稍后再试"),

    /**
     * 用户不存在
     */
    USER_NOT_FOUND(10404, "账号或密码错误"),

    /**
     * 该账号已被禁用
     */
    USER_NOT_ENABLE(10405, "该账号已被禁用"),

    /**
     * 用户未注册
     */
    USER_NOT_REGISTERED(10406, "用户未注册"),

    /**
     * 验证码错误
     */
    CAPTCHA_ERROR(10407, "验证码错误"),

    /**
     * 验证码已过期
     */
    CAPTCHA_EXPIRED(10408, "验证码已过期"),
    ;

    /** 认证错误码 */
    private final Integer code;

    /** 提示信息 */
    private final String msg;
}
