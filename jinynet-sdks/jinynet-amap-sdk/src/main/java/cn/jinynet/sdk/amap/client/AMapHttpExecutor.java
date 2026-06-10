package cn.jinynet.sdk.amap.client;

import cn.jinynet.sdk.amap.config.AmapProperties;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.amap.types.exception.AmapHttpException;
import cn.jinynet.sdk.amap.utils.SignGenerator;
import cn.jinynet.sdk.base.spi.SdkApi;
import cn.jinynet.sdk.base.spi.SdkRequestContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Http 请求执行器
 * <p>
 * 负责：
 * <ul>
 *     <li>请求 URL 构建（含签名参数）</li>
 *     <li>同步 HTTP 请求执行</li>
 *     <li>异常统一包装为 {@link AmapHttpException}</li>
 *     <li>向 {@link SdkRequestContext} 写入 provider / url / params 元信息，供上层切面记录结构化日志</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class AMapHttpExecutor {

    private final AmapProperties config;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    public AMapHttpExecutor(AmapProperties config, OkHttpClient okHttpClient) {
        this.config = config;
        this.okHttpClient = okHttpClient;
        this.objectMapper = new ObjectMapper();
    }

//    /**
//     * 执行 GET 请求并返回字符串响应
//     */
//    public String getString(String path, AmapRequest request) {
//        return getStringInternal(path, request, null);
//    }
//
//    /**
//     * 执行 GET 请求并返回字符串响应（传入 SdkApi 可为切面提供更精确的 provider/description）
//     */
//    public String getString(SdkApi api, AmapRequest request) {
//        return getStringInternal(api.getPath(), request, api);
//    }
//
//    /**
//     * 执行 GET 请求并返回字节数组响应（用于静态地图等场景）
//     */
//    public byte[] getBytes(String path, AmapRequest request) {
//        HttpUrl url = buildHttpUrl(path, request);
//        Map<String, String> params = buildParams(request);
//        SdkRequestContext.set(null, url.toString(), params);
//        try (Response response = doExecute(url)) {
//            ResponseBody body = response.body();
//            if (body == null) {
//                throw new AmapHttpException("高德接口返回空数据");
//            }
//            return body.bytes();
//        } catch (IOException e) {
//            throw new AmapHttpException("读取响应失败: " + e.getMessage(), e);
//        }
//    }

    /**
     * 执行 GET 请求并返回字节数组响应（传入 SdkApi 可为切面提供更精确的 provider/description）
     */
    public byte[] getBytes(SdkApi api, AmapRequest request) {
        HttpUrl url = buildHttpUrl(api.getPath(), request);
        Map<String, String> params = buildParams(request);
        SdkRequestContext.set(api, url.toString(), params);
        try (Response response = doExecute(url)) {
            ResponseBody body = response.body();
            if (body == null) {
                throw new AmapHttpException("高德接口返回空数据");
            }
            return body.bytes();
        } catch (IOException e) {
            throw new AmapHttpException("读取响应失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行 GET 请求并解析为响应对象
     */
    public <T extends AmapBaseResponse> T get(String path, AmapRequest request, Class<T> clazz) {
        return getInternal(path, request, clazz, null);
    }

    /**
     * 执行 GET 请求并解析为响应对象（推荐：传递 SdkApi 可获得更准确的 provider/description 日志）
     */
    public <T extends AmapBaseResponse> T get(SdkApi api, AmapRequest request, Class<T> clazz) {
        return getInternal(api.getPath(), request, clazz, api);
    }

    private String getStringInternal(String path, AmapRequest request, SdkApi api) {
        HttpUrl url = buildHttpUrl(path, request);
        Map<String, String> params = buildParams(request);
        SdkRequestContext.set(api, url.toString(), params);
        try (Response response = doExecute(url)) {
            ResponseBody body = response.body();
            if (body == null) {
                throw new AmapHttpException("高德接口返回空数据");
            }
            return body.string();
        } catch (IOException e) {
            throw new AmapHttpException("读取响应失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行 GET 请求并解析为响应对象（传入 SdkApi 可为切面提供更精确的 provider/description）
     */
    private <T extends AmapBaseResponse> T getInternal(String path, AmapRequest request, Class<T> clazz, SdkApi api) {
        String json = getStringInternal(path, request, api);
        try {
            T t = objectMapper.readValue(json, clazz);
            if (t == null) {
                throw new AmapHttpException("响应解析失败，返回对象为 null");
            }
            if (!t.isSuccess()) {
                throw new AmapHttpException(t.getInfo(), t.getInfocode());
            }
            return t;
        } catch (IOException e) {
            throw new AmapHttpException("JSON解析失败: " + e.getMessage(), e);
        }
    }

    private Response doExecute(HttpUrl url) {
        Request okRequest = new Request.Builder().url(url).get().build();
        try {
            Response response = okHttpClient.newCall(okRequest).execute();
            if (!response.isSuccessful()) {
                throw new AmapHttpException("HTTP " + response.code() + " " + response.message());
            }
            return response;
        } catch (IOException e) {
            throw new AmapHttpException("网络请求异常: " + e.getMessage(), e);
        }
    }

    private HttpUrl buildHttpUrl(String path, AmapRequest request) {
        Map<String, String> params = buildParams(request);
        HttpUrl base = HttpUrl.parse(config.getBaseUrl());
        if (base == null) {
            throw new AmapHttpException("无效的高德 baseUrl: " + config.getBaseUrl());
        }
        HttpUrl.Builder urlBuilder = base.newBuilder();
        if (path != null && !path.isEmpty()) {
            String p = path.startsWith("/") ? path.substring(1) : path;
            for (String seg : p.split("/")) {
                if (!seg.isEmpty()) {
                    urlBuilder.addPathSegment(seg);
                }
            }
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isEmpty()) {
                continue;
            }
            urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
        }
        return urlBuilder.build();
    }

    private Map<String, String> buildParams(AmapRequest request) {
        Map<String, String> params = new TreeMap<>(request.toParamMap());
        params.put("key", config.getKey());
        if (config.getSecret() != null && !config.getSecret().isEmpty()) {
            String sig = SignGenerator.generate(params, config.getSecret());
            params.put("sig", sig);
        }
        return params;
    }
}
