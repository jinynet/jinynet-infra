package cn.jinynet.starter.crypto.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 密钥对
 *
 * @author jinty
 * @since 2024/5/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeyPair {
    /**
     * 私钥
     */
    private String privateKey;
    /**
     * 公钥
     */
    private String publicKey;
}
