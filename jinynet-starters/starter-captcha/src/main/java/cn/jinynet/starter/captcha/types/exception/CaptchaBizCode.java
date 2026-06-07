package cn.jinynet.starter.captcha.types.exception;

import cn.jinynet.starter.common.types.exception.BizCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 验证码业务状态码
 * <p>
 * 可定义范围10300-10399
 *
 * @author jinty
 */
@Getter
@AllArgsConstructor
public enum CaptchaBizCode implements BizCode {
    /**
     * 验证码错误
     */
    ERROR(10300, "验证码错误"),
    /**
     * 验证码无效
     */
    INVALID(10301, "验证码无效"),
    /**
     * 验证码已过期
     */
    EXPIRED(10302, "验证码已过期"),
    /**
     * 验证码发送频率过高
     */
    LIMIT(10303, "验证码发送频率过高，请稍后再试"),

    ;
    private final Integer code;
    private final String msg;
}
