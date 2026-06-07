package cn.jinynet.starter.mail.types.exception;

import cn.jinynet.starter.common.types.exception.BizException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 邮件业务异常
 *
 * @author jinty
 */
@Slf4j
public class EmailException extends BizException {
    /**
     * 错误码
     */
    @Getter
    private final EmailBizCode bizCode;

    public EmailException(EmailBizCode bizCode) {
        super(bizCode);
        this.bizCode = bizCode;
    }

}
