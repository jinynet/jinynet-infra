package cn.jinynet.sdk.llm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 大语言模型配置
 * <p>
 * 通过 {@code llm.*} 前缀在 application.yml 中配置。
 * 示例：
 * <pre>
 * llm:
 *   api-key: your-api-key          # 必填，LLM API Key
 *   base-url: https://api.deepseek.com  # 可选，默认值
 *   model: deepseek-chat           # 可选，默认模型
 *   temperature: 0.7              # 可选，生成温度，默认 0.7
 *   max-tokens: 2048              # 可选，最大 token 数，默认 2048
 *   connect-timeout: 30000        # 可选，连接超时（毫秒），默认 30000
 *   read-timeout: 120000          # 可选，读取超时（毫秒），默认 120000
 * </pre>
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = "llm")
public class LlmProperties {

    /**
     * LLM API Key，必填
     */
    private String apiKey;

    /**
     * API 基础 URL
     */
    private String baseUrl = "https://api.deepseek.com";

    /**
     * 默认模型
     */
    private String model = "deepseek-chat";

    /**
     * 生成温度
     */
    private Double temperature = 0.7;

    /**
     * 最大 token 数
     */
    private Integer maxTokens = 2048;

    /**
     * 连接超时时间（毫秒）
     */
    private long connectTimeout = 30000;

    /**
     * 读取超时时间（毫秒，流式需要更长）
     */
    private long readTimeout = 120000;
}
