package cn.jinynet.sdk.base.spi;

import java.util.HashMap;
import java.util.Map;

/**
 * SDK 运行时请求上下文（基于 ThreadLocal）。
 * <p>
 * 用于在实际发起第三方请求时，向 {@link cn.jinynet.sdk.base.aspect.SdkLogAspect} 提供真实的：
 * <ul>
 *     <li>请求 URL（完整 URL，含查询参数前的基础 URL 等）</li>
 *     <li>请求参数（Map 脱敏）</li>
 *     <li>接口元信息 {@link SdkApi}</li>
 * </ul>
 * 以便切面可以准确记录服务提供商、接口 URL、接口描述、请求参数等元数据。
 *
 * @author jinty
 * @since 1.0
 */
public class SdkRequestContext {

    private static final ThreadLocal<Holder> HOLDER = ThreadLocal.withInitial(Holder::new);

    /**
     * 设置当前请求的元信息。
     *
     * @param provider    服务提供商
     * @param description 接口描述
     * @param url         请求 URL
     * @param params      请求参数（key 为字段名，value 为原始值；由切面自行脱敏）
     */
    public static void set(String provider, String description, String url, Map<String, ?> params) {
        Holder h = HOLDER.get();
        h.provider = provider;
        h.description = description;
        h.url = url;
        h.params = params != null ? params : null;
    }

    /**
     * 设置当前请求使用的接口元信息。
     *
     * @param api    接口枚举（实现了 {@link SdkApi}）
     * @param url    实际请求 URL（完整 URL）
     * @param params 请求参数
     */
    public static void set(SdkApi api, String url, Map<String, ?> params) {
        if (api == null) {
            set(null, null, url, params);
        } else {
            set(api.getProvider(), api.getDescription(), url, params);
        }
    }

    /**
     * 取当前线程上的 provider（调用方无需关心此方法，由切面内部使用）。
     */
    public static String getProvider() {
        return HOLDER.get().provider;
    }

    public static String getDescription() {
        return HOLDER.get().description;
    }

    public static String getUrl() {
        return HOLDER.get().url;
    }

    public static Map<String, ?> getParams() {
        return HOLDER.get().params;
    }

    /**
     * 清除当前线程上下文（由切面 finally 中调用，避免污染后续复用线程池线程）。
     */
    public static void clear() {
        HOLDER.remove();
    }

    private static class Holder {
        String provider;
        String description;
        String url;
        Map<String, ?> params;
    }
}
