package cn.jinynet.sdk.base.spi;

/**
 * SDK 接口元信息基础接口。
 * <p>
 * 所有第三方 SDK 的接口枚举都应实现此接口，
 * 以便统一提供 {@code provider} / {@code url} / {@code description} 等元信息，
 * 供 {@link cn.jinynet.sdk.base.aspect.SdkLogAspect} 记录结构化调用日志。
 *
 * @author jinty
 * @since 1.0
 */
public interface SdkApi {
    /**
     * 服务提供商（如 "高德地图"、"阿里云"）
     */
    String getProvider();

    /**
     * 接口描述（如 "地理编码接口"）
     */
    String getDescription();

    /**
     * 接口基础 URL（不含查询参数）
     */
    String getUrl();

    /**
     * 请求路径（相对路径，可用于拼接 URL）
     */
    String getPath();

    /**
     * 请求方法（GET / POST 等）
     */
    String getMethod();
}
