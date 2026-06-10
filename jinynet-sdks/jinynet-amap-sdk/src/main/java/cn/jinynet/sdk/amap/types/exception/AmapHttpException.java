package cn.jinynet.sdk.amap.types.exception;

import cn.jinynet.sdk.base.types.exception.SdkException;

/**
 * 高德地图 HTTP 请求异常
 *
 * @author jinty
 * @since 1.0
 */
public class AmapHttpException extends SdkException {

    public AmapHttpException(String message) {
        super(message);
    }

    public AmapHttpException(String message, Throwable cause) {
        super(message, cause);
    }

    public AmapHttpException(String rawCode, String message) {
        super(rawCode, message);
    }

    public AmapHttpException(String rawCode, String message, Throwable cause) {
        super(rawCode, message, 1, cause);
    }
}
