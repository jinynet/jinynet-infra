package cn.jinynet.sdk.llm.types.exception;

import cn.jinynet.sdk.base.types.exception.SdkException;

/**
 * 大语言模型调用异常
 *
 * @author jinty
 * @since 1.0
 */
public class LlmException extends SdkException {

    public LlmException(String message) {
        super(message);
    }

    public LlmException(String message, Throwable cause) {
        super(message, cause);
    }

    public LlmException(String rawCode, String message) {
        super(rawCode, message);
    }

    public LlmException(String rawCode, String message, Throwable cause) {
        super(rawCode, message, 1, cause);
    }
}
