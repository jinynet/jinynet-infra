package cn.jinynet.sdk.amap.types.exception;

/**
 * todo
 *
 * @author jinty
 * @since 1.0
 */
public class AmapHttpException extends RuntimeException {
    public AmapHttpException(String message) {
        super(message);
    }
    public AmapHttpException(String message, Throwable cause) {
        super(message, cause);
    }
}
