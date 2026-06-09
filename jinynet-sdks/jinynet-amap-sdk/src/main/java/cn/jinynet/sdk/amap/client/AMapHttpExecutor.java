package cn.jinynet.sdk.amap.client;

import cn.jinynet.sdk.amap.config.AmapProperties;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.exception.AmapHttpException;
import cn.jinynet.sdk.amap.types.AmapRequest;
import cn.jinynet.sdk.amap.utils.SignGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Http 请求执行器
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

    public String getString(String path, AmapRequest request) {
        try {
            // 1. 构建参数（排序 + 自动加 key + 签名）
            Map<String, String> params = buildParams(request);

            // 2. 构建完整 URL
            HttpUrl httpUrl = buildHttpUrl(path, params);

            // 3. 构建 Request
            Request okRequest = new Request.Builder()
                    .url(httpUrl)
                    .get()
                    .build();

            // 4. 执行请求
            log.debug("高德接口请求：{}", httpUrl);
            try (Response response = okHttpClient.newCall(okRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new AmapHttpException("高德接口请求失败，HTTP状态码：" + response.code());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AmapHttpException("高德接口返回空数据");
                }
                String res = body.string();
                log.debug("高德接口返回：{}", res);
                return res;
            }
        } catch (IOException e) {
            log.error("网络请求异常", e);
            throw new AmapHttpException("网络请求异常", e);
        }
    }

    public byte[] getBytes(String path, AmapRequest request) {
        try {
            // 1. 构建参数（排序 + 自动加 key + 签名）
            Map<String, String> params = buildParams(request);

            // 2. 构建完整 URL
            HttpUrl httpUrl = buildHttpUrl(path, params);

            // 3. 构建 Request
            Request okRequest = new Request.Builder()
                    .url(httpUrl)
                    .get()
                    .build();

            // 4. 执行请求
            try (Response response = okHttpClient.newCall(okRequest).execute()) {
                if (!response.isSuccessful()) {
                    throw new AmapHttpException("高德接口请求失败，HTTP状态码：" + response.code());
                }

                ResponseBody body = response.body();
                if (body == null) {
                    throw new AmapHttpException("高德接口返回空数据");
                }
                return body.bytes();
            }
        } catch (IOException e) {
            log.error("网络请求异常", e);
            throw new AmapHttpException("网络请求异常", e);
        }
    }


    // ==================== 带返回对象解析的 GET ====================
    public <T extends AmapBaseResponse> T get(String path, AmapRequest request, Class<T> clazz) {
        String json = getString(path, request);
        T t;
        if (json.startsWith("{")) {
            try {
                t = objectMapper.readValue(json, clazz);
                if (!t.isSuccess()) {
                    throw new AmapHttpException(t.getInfo());
                }
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        } else {
            t = null;
        }
        return t;
    }


    /**
     * 构建参数（含签名）
     *
     * @param request 请求参数对象
     * @return map参数
     */
    private Map<String, String> buildParams(AmapRequest request) {
        // TreeMap 自动按 ASCII 排序（高德签名必须排序）

        // 放入请求 DTO 里的所有参数
        Map<String, String> params = new TreeMap<>(request.toParamMap());

        // 自动填入 key
        params.put("key", config.getKey());

        // 自动签名
        if (config.getSecret() != null && !config.getSecret().isEmpty()) {
            String sig = SignGenerator.generate(params, config.getSecret());
            params.put("sig", sig);
        }

        return params;
    }

    // ==================== OkHttp 专用构建 URL ====================
    private HttpUrl buildHttpUrl(String path, Map<String, String> params) {
        HttpUrl.Builder urlBuilder = Objects.requireNonNull(HttpUrl.parse(config.getBaseUrl())).newBuilder();

        // 拼接路径
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        urlBuilder.addPathSegments(path);

        // 拼接参数
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.isEmpty()) continue;
            urlBuilder.addQueryParameter(key, value);
        }

        return urlBuilder.build();
    }
}
