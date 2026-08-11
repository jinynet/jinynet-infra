package cn.jinynet.sdk.llm.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天补全响应
 *
 * @author jinty
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /**
     * 回复内容
     */
    private String content;

    /**
     * 实际使用的模型
     */
    private String model;

    /**
     * 结束原因（如 stop、length 等）
     */
    private String finishReason;
}
