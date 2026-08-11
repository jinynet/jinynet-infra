package cn.jinynet.sdk.llm.client;

/**
 * 流式聊天回调接口
 * <p>
 * 用于 {@link LlmHttpExecutor#streamChatCompletion} 逐片段回调。
 *
 * @author jinty
 * @since 1.0
 */
public interface StreamHandler {

    /**
     * 每收到一个文本片段时回调
     *
     * @param content 文本片段
     */
    void onContent(String content);

    /**
     * 流结束时回调完整内容
     *
     * @param fullContent 完整文本
     */
    void onComplete(String fullContent);

    /**
     * 出错时回调
     *
     * @param error 异常
     */
    void onError(Throwable error);
}
