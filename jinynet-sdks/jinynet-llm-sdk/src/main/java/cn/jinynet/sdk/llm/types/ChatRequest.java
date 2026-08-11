package cn.jinynet.sdk.llm.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 聊天补全请求
 *
 * @author jinty
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequest {

    /**
     * 消息列表
     */
    private List<ChatMessage> messages;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 生成温度
     */
    private Double temperature;

    /**
     * 最大 token 数（序列化为 OpenAI 兼容的 {@code max_tokens} 字段）
     */
    @JsonProperty("max_tokens")
    private Integer maxTokens;

    /**
     * 是否启用流式输出
     */
    private Boolean stream;
}
