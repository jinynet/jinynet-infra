package cn.jinynet.starter.crypto.handler;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.nio.charset.StandardCharsets;

/**
 * Base64加解码处理器
 *
 * @author jinty
 */
@Slf4j
public class Base64CryptHandler implements CryptHandler {
    @Override
    public <T> String encode(T value) {
        if (value == null) {
            return null;
        }
        // 编码逻辑（根据类型序列化为字符串）
        String rawValue = serializeToString(value, value.getClass());
        return Base64.encodeBase64String(rawValue.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public  String decode(String content) {
        if (content == null) {
            return null;
        }
        return new String(Base64.decodeBase64(content), StandardCharsets.UTF_8);
    }

}
