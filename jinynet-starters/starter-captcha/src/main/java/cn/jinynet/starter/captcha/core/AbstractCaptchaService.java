package cn.jinynet.starter.captcha.core;

import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.cache.CaptchaMetadata;
import cn.jinynet.starter.captcha.types.captcha.AbstractCaptcha;
import cn.jinynet.starter.captcha.types.exception.CaptchaBizCode;
import cn.jinynet.starter.captcha.types.exception.CaptchaException;
import cn.jinynet.starter.common.utils.IdUtil;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.Strings;

@Getter
@Accessors(fluent = true)
public abstract class AbstractCaptchaService {
    private final String cachePrefix;
    private final CaptchaCache captchaCache;

    protected AbstractCaptchaService(String cachePrefix, CaptchaCache captchaCache) {
        this.cachePrefix = cachePrefix;
        this.captchaCache = captchaCache;

    }

    /**
     * 生成验证码ID
     *
     * @return 验证码ID
     */
    public String genCaptchaId() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 生成验证码
     *
     * @return 图片验证码信息
     */
    public abstract AbstractCaptcha create();

    /**
     * 验证验证码
     *
     * @param id   验证码id
     * @param code 验证码
     */
    public void validate(String id, String code) {
        CaptchaException.throwIf(code == null || id == null, CaptchaBizCode.INVALID);
        CaptchaMetadata captchaMetadata = get(id);
        CaptchaException.throwIf(captchaMetadata == null, CaptchaBizCode.INVALID);
        CaptchaException.throwIf(captchaMetadata.isExpired(), CaptchaBizCode.EXPIRED);
        CaptchaException.throwIf(!Strings.CS.equals(code, captchaMetadata.getCode()), CaptchaBizCode.ERROR);
        delete(id);

    }

    /**
     * 获取验证码
     *
     * @param id 验证码id
     * @return 图片验证码信息
     */
    public CaptchaMetadata get(String id) {
        return captchaCache.get(cachePrefix, id);
    }

    /**
     * 删除验证码
     *
     * @param id 验证码id
     */
    public void delete(String id) {
        captchaCache.delete(cachePrefix, id);
    }
}
