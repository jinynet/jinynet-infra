package cn.jinynet.sdk.llm.api;

import cn.jinynet.sdk.base.spi.SdkApi;
import lombok.Getter;

/**
 * 大语言模型开放接口枚举（实现 {@link SdkApi}，统一提供 provider/url/description 元信息）。
 *
 * @author jinty
 * @since 1.0
 */
@Getter
public enum LlmApi implements SdkApi {

    CHAT_COMPLETIONS("聊天补全", "/v1/chat/completions", "POST"),
    ;

    private static final String PROVIDER = "LLM";

    private final String description;
    private final String path;
    private final String method;

    LlmApi(String description, String path, String method) {
        this.description = description;
        this.path = path;
        this.method = method;
    }

    @Override
    public String getProvider() {
        return PROVIDER;
    }

    @Override
    public String getUrl() {
        return path;
    }
}
