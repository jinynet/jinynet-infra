package cn.jinynet.sdk.base.types.exception;

import lombok.Getter;

/**
 * SDK 调用异常
 * <p>
 * 所有第三方接口调用发生的异常统一包装为此异常，包含：
 * <ul>
 *     <li>网络层异常（连接超时、读写超时等）</li>
 *     <li>协议层异常（HTTP 非 2xx 状态码）</li>
 *     <li>业务层异常（第三方返回错误码）</li>
 *     <li>解析异常（JSON 反序列化失败）</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
@Getter
public class SdkException extends RuntimeException {

    /**
     * 第三方原始错误码（无则传 null）
     */
    private final String rawCode;

    /**
     * 重试尝试次数（切面填充，便于定位问题）
     */
    private final int attempt;

    public SdkException(String message) {
        super(message);
        this.rawCode = null;
        this.attempt = 1;
    }

    public SdkException(String message, Throwable cause) {
        super(message, cause);
        this.rawCode = null;
        this.attempt = 1;
    }

    public SdkException(String rawCode, String message) {
        super(message);
        this.rawCode = rawCode;
        this.attempt = 1;
    }

    public SdkException(String rawCode, String message, int attempt) {
        super(message);
        this.rawCode = rawCode;
        this.attempt = attempt;
    }

    public SdkException(String rawCode, String message, int attempt, Throwable cause) {
        super(message, cause);
        this.rawCode = rawCode;
        this.attempt = attempt;
    }

}
