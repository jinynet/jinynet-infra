package cn.jinynet.starter.crypto.utils;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.BCUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.SM2;
import cn.jinynet.starter.crypto.types.KeyPair;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.Strings;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPublicKey;

/**
 * Sm2非对称加密工具类
 *
 * @author jinty
 * @since 2024/4/26
 */
@UtilityClass

public class Sm2Utils {

    /**
     * 获取默认的SM2密钥对
     *
     * <ul>
     * <li>创建人：jinty </li>
     * <li>创建时间：2024/5/10 </li>
     * <li>修改备注：</li>
     * </ul>
     *
     * @return 密钥对
     */
    public static KeyPair createKeyPair() {
        // 构造SM2密钥对
        SM2 sm2 = SmUtil.sm2();
        // 获取私钥
        byte[] privateKey = BCUtil.encodeECPrivateKey(sm2.getPrivateKey());
        String privateKeyHex = HexUtil.encodeHexStr(privateKey);
        // 获取公钥
        byte[] publicKey = ((BCECPublicKey) sm2.getPublicKey()).getQ().getEncoded(false);
        String publicKeyHex = HexUtil.encodeHexStr(publicKey);
        // 返回密钥对
        return new KeyPair(privateKeyHex, publicKeyHex);
    }

    /**
     * 使用公钥加密
     *
     * <ul>
     * <li>创建人：jinty </li>
     * <li>创建时间：2024/5/10 </li>
     * <li>修改备注：</li>
     * </ul>
     *
     * @param publicKey 公钥串
     * @param oriStr    原始数据串
     * @return java.lang.String
     */
    public static String encryptByPublicKey(String publicKey, String oriStr) {
        // 构造SM2对象
        SM2 sm2 = SmUtil.sm2(null, publicKey);
        // 使用公钥加密
        return sm2.encryptHex(oriStr, KeyType.PublicKey);
    }

    /**
     * 私钥解密
     *
     * <ul>
     * <li>创建人：jinty </li>
     * <li>创建时间：2024/5/10 </li>
     * <li>修改备注：</li>
     * </ul>
     *
     * @param privateKey 私钥串（十六进制格式）
     * @param encryptStr 加密串
     * @return java.lang.String 解密串
     */
    public static String decryptByPrivateKey(String privateKey, String encryptStr) {
        // 兼容带双引号的加密串
        if (Strings.CS.contains(encryptStr, "\"")) {
            encryptStr = encryptStr.replace("\"", "");
        }
        // 兼容不带04前缀的加密串
        if (!Strings.CS.startsWith(encryptStr, "04")) {
            encryptStr = "04" + encryptStr;
        }
        // 构造 SM2 对象，直接用十六进制字符串
        SM2 sm2 = SmUtil.sm2(privateKey, null);
        // 使用私钥解密
        return sm2.decryptStr(encryptStr, KeyType.PrivateKey);
    }


}
