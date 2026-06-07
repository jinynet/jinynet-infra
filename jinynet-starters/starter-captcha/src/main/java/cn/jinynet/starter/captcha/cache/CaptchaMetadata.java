package cn.jinynet.starter.captcha.cache;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 验证码缓存元素
 */
@Data
public class CaptchaMetadata implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 验证码唯一标识
     */
    private String id;
    /**
     * 验证码
     */
    private String code;
    /**
     * 创建时间戳（毫秒)
     */
    private long createTime;
    /**
     * 过期时间(秒)
     */
    private long expires;
    /**
     * 续期时间
     */
    private long renewTime = -1L;

    /**
     * 验证码是否过期
     *
     * @return true: 过期
     */
    @JsonIgnore
    public boolean isExpired() {
        long expireTime;
        if (renewTime > 0) {
            expireTime = renewTime + expires * 1000;
        } else {
            expireTime = createTime + expires * 1000;
        }
        long currentTimeMillis = System.currentTimeMillis();
        return currentTimeMillis > expireTime;
    }

    public static CaptchaMetadata of(String id, String code, long expires) {
        CaptchaMetadata metadata = new CaptchaMetadata();
        metadata.setId(id);
        metadata.setCode(code);
        metadata.setExpires(expires);
        metadata.setCreateTime(System.currentTimeMillis());
        return metadata;
    }
}

