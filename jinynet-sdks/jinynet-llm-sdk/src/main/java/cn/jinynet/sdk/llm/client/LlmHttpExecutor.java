package cn.jinynet.sdk.llm.client;

import cn.jinynet.sdk.base.spi.SdkRequestContext;
import cn.jinynet.sdk.llm.api.LlmApi;
import cn.jinynet.sdk.llm.config.LlmProperties;
import cn.jinynet.sdk.llm.types.ChatRequest;
import cn.jinynet.sdk.llm.types.ChatResponse;
import cn.jinynet.sdk.llm.types.exception.LlmException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * LLM HTTP 请求执行器
 * <p>
 * 负责：
 * <ul>
 *     <li>同步聊天补全请求（POST /v1/chat/completions）</li>
 *     <li>流式聊天补全请求（SSE 逐行解析）</li>
 *     <li>异常统一包装为 {@link LlmException}</li>
 *     <li>向 {@link SdkRequestContext} 写入 provider / url / params 元信息，供上层切面记录结构化日志</li>
 * </ul>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class LlmHttpExecutor {

    private final LlmProperties properties;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    public LlmHttpExecutor(LlmProperties properties, OkHttpClient okHttpClient) {
        this.properties = properties;
        this.okHttpClient = okHttpClient;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 同步聊天补全
     * <p>
     * 发送 POST 请求，解析 JSON 响应，提取 {@code choices[0].message.content} 返回 {@link ChatResponse}。
     *
     * @param request 聊天请求
     * @return 聊天响应
     * @throws LlmException 调用异常
     */
    public ChatResponse chatCompletion(ChatRequest request) {
        String url = buildUrl();
        SdkRequestContext.set(LlmApi.CHAT_COMPLETIONS, url, buildContextParams(request));
        try {
            String bodyJson = objectMapper.writeValueAsString(request);
            Request okRequest = buildRequest(url, bodyJson);
            try (Response response = okHttpClient.newCall(okRequest).execute()) {
                ResponseBody responseBody = response.body();
                if (responseBody == null) {
                    throw new LlmException("LLM 接口返回空数据");
                }
                String json = responseBody.string();
                if (!response.isSuccessful()) {
                    throw new LlmException(String.valueOf(response.code()),
                            "HTTP " + response.code() + " " + response.message() + ": " + json);
                }
                JsonNode root = objectMapper.readTree(json);
                JsonNode choices = root.path("choices");
                if (!choices.isArray() || choices.isEmpty()) {
                    throw new LlmException("LLM 响应缺少 choices 字段: " + json);
                }
                JsonNode firstChoice = choices.get(0);
                String content = firstChoice.path("message").path("content").asText("");
                String finishReason = firstChoice.path("finish_reason").asText(null);
                String model = root.path("model").asText(null);
                return new ChatResponse(content, model, finishReason);
            }
        } catch (LlmException e) {
            throw e;
        } catch (IOException e) {
            throw new LlmException("LLM 请求异常: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new LlmException("LLM 调用异常: " + e.getMessage(), e);
        }
    }

    /**
     * 流式聊天补全
     * <p>
     * 发送 stream=true 的 POST 请求，逐行读取 SSE 响应（{@code data: } 前缀），
     * 解析每个 chunk 的 {@code choices[0].delta.content}，回调 {@link StreamHandler}。
     * 收到 {@code data: [DONE]} 时流结束，回调 {@link StreamHandler#onComplete(String)}。
     *
     * @param request 聊天请求（stream 字段应为 true）
     * @param handler 流式回调
     * @throws LlmException 调用异常（同时也会通过 handler.onError 回调）
     */
    public void streamChatCompletion(ChatRequest request, StreamHandler handler) {
        String url = buildUrl();
        SdkRequestContext.set(LlmApi.CHAT_COMPLETIONS, url, buildContextParams(request));
        StringBuilder fullContent = new StringBuilder();
        try {
            String bodyJson = objectMapper.writeValueAsString(request);
            Request okRequest = buildRequest(url, bodyJson);
            try (Response response = okHttpClient.newCall(okRequest).execute()) {
                ResponseBody responseBody = response.body();
                if (responseBody == null) {
                    throw new LlmException("LLM 流式接口返回空数据");
                }
                if (!response.isSuccessful()) {
                    String errorText = responseBody.string();
                    throw new LlmException(String.valueOf(response.code()),
                            "HTTP " + response.code() + " " + response.message() + ": " + errorText);
                }
                BufferedSource source = responseBody.source();
                while (!source.exhausted()) {
                    String line = source.readUtf8Line();
                    if (line == null) {
                        break;
                    }
                    if (line.isEmpty()) {
                        continue;
                    }
                    if (!line.startsWith("data:")) {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if (data.equals("[DONE]")) {
                        break;
                    }
                    JsonNode chunk = objectMapper.readTree(data);
                    JsonNode choices = chunk.path("choices");
                    if (choices.isArray() && !choices.isEmpty()) {
                        JsonNode delta = choices.get(0).path("delta");
                        String content = delta.path("content").asText("");
                        if (!content.isEmpty()) {
                            fullContent.append(content);
                            handler.onContent(content);
                        }
                    }
                }
                handler.onComplete(fullContent.toString());
            }
        } catch (LlmException e) {
            handler.onError(e);
        } catch (IOException e) {
            handler.onError(new LlmException("LLM 流式请求异常: " + e.getMessage(), e));
        } catch (Exception e) {
            handler.onError(new LlmException("LLM 流式调用异常: " + e.getMessage(), e));
        }
    }

    /**
     * 构建完整请求 URL
     */
    private String buildUrl() {
        return properties.getBaseUrl() + LlmApi.CHAT_COMPLETIONS.getPath();
    }

    /**
     * 构建 OkHttp Request
     */
    private Request buildRequest(String url, String bodyJson) {
        RequestBody body = RequestBody.create(bodyJson, MediaType.parse("application/json; charset=utf-8"));
        return new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + properties.getApiKey())
                .header("Content-Type", "application/json")
                .post(body)
                .build();
    }

    /**
     * 构建请求上下文参数（供切面记录日志）
     */
    private Map<String, Object> buildContextParams(ChatRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("model", request.getModel());
        params.put("temperature", request.getTemperature());
        params.put("maxTokens", request.getMaxTokens());
        params.put("stream", request.getStream());
        return params;
    }
}
