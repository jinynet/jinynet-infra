package cn.jinynet.sdk.llm.client;

import cn.jinynet.sdk.llm.config.LlmProperties;
import cn.jinynet.sdk.llm.types.ChatMessage;
import cn.jinynet.sdk.llm.types.ChatRequest;
import cn.jinynet.sdk.llm.types.ChatResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 大语言模型客户端（Spring Bean）
 * <p>
 * 提供同步聊天、流式聊天及便捷方法。调用前会自动填充 {@link LlmProperties} 中的默认值
 * （model / temperature / maxTokens），仅当请求字段为 null 时才覆盖。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class LlmClient {

    private final LlmHttpExecutor httpExecutor;
    private final LlmProperties properties;

    public LlmClient(LlmHttpExecutor httpExecutor, LlmProperties properties) {
        this.httpExecutor = httpExecutor;
        this.properties = properties;
    }

    /**
     * 同步聊天补全
     *
     * @param request 聊天请求
     * @return 聊天响应
     */
    public ChatResponse chatCompletion(ChatRequest request) {
        ChatRequest filled = fillDefaults(request);
        filled.setStream(false);
        return httpExecutor.chatCompletion(filled);
    }

    /**
     * 流式聊天补全
     *
     * @param request 聊天请求
     * @param handler 流式回调
     */
    public void streamChatCompletion(ChatRequest request, StreamHandler handler) {
        ChatRequest filled = fillDefaults(request);
        filled.setStream(true);
        httpExecutor.streamChatCompletion(filled, handler);
    }

    /**
     * 便捷方法：同步简单聊天
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @return 回复内容
     */
    public String chat(String systemPrompt, String userMessage) {
        ChatRequest request = ChatRequest.builder()
                .messages(List.of(
                        new ChatMessage("system", systemPrompt),
                        new ChatMessage("user", userMessage)
                ))
                .build();
        return chatCompletion(request).getContent();
    }

    /**
     * 便捷方法：流式简单聊天
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @param handler      流式回调
     */
    public void streamChat(String systemPrompt, String userMessage, StreamHandler handler) {
        ChatRequest request = ChatRequest.builder()
                .messages(List.of(
                        new ChatMessage("system", systemPrompt),
                        new ChatMessage("user", userMessage)
                ))
                .build();
        streamChatCompletion(request, handler);
    }

    /**
     * 填充默认值（model / temperature / maxTokens），仅当请求字段为 null 时使用 properties 中的默认值
     */
    private ChatRequest fillDefaults(ChatRequest request) {
        return ChatRequest.builder()
                .messages(request.getMessages())
                .model(request.getModel() != null ? request.getModel() : properties.getModel())
                .temperature(request.getTemperature() != null ? request.getTemperature() : properties.getTemperature())
                .maxTokens(request.getMaxTokens() != null ? request.getMaxTokens() : properties.getMaxTokens())
                .stream(request.getStream())
                .build();
    }
}
