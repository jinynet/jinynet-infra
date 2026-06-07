package cn.jinynet.starter.captcha.types.captcha;

import cn.jinynet.starter.captcha.cache.CaptchaMetadata;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

public abstract class AbstractCaptcha {
    /**
     * 验证码缓存数据, 不返回给前端
     */
    @JsonIgnore
    @Getter
    @Setter
    protected CaptchaMetadata cacheData;

    public AbstractCaptcha(CaptchaMetadata cacheData) {
        this.cacheData = cacheData;
    }

    /**
     * 获取验证码id
     *
     * @return 验证码id
     */
    public String getId() {
        return cacheData.getId();
    }
}
