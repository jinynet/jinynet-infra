package cn.jinynet.starter.common.types.exception;

/**
 * 基础业务异常
 *
 * @author jinty
 * @since 1.0
 */
public class BaseBizException extends BizException {

    public BaseBizException(String msg) {
        super(msg);
    }
    public BaseBizException(BaseBizCode bizCode) {
        super(bizCode);
    }
    public BaseBizException(BaseBizCode bizCode, String msg) {
        super(bizCode, msg);
    }
}
