package cn.jinynet.starter.crypto.handler;

import cn.jinynet.starter.crypto.utils.Sm4Utils;
import lombok.extern.slf4j.Slf4j;

/**
 * SM4加解密处理器
 *
 * @author jinty
 */
@Slf4j
public class Sm4CryptHandler implements CryptHandler {
    /**
     * 加密密钥
     */
    private final String key;

    public Sm4CryptHandler(String key) {
        this.key = key;
    }

    @Override
    public <T> String encode(T content) {
        if (content == null) {
            return null;
        }
        return Sm4Utils.encrypt(serializeToString(content, content.getClass()), key);
    }

    @Override
    public String decode(String content) {
        if (content == null) {
            return null;
        }
        return Sm4Utils.decrypt(content, key);
    }
}
