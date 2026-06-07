package cn.jinynet.starter.rbac.types.exception;

import cn.jinynet.starter.common.types.exception.BizException;

/**
 * 认证业务异常
 *
 * @author jinty
 */
public class AuthBizException extends BizException {

    public AuthBizException(AuthBizCode bizCode) {
        super(bizCode);
    }

    public AuthBizException(AuthBizCode authBizCode, String tip) {
        super(authBizCode, tip);
    }

    public static void throwIf(boolean condition, AuthBizCode bizCode) {
        if (condition) {
            throw new AuthBizException(bizCode);
        }
    }
}