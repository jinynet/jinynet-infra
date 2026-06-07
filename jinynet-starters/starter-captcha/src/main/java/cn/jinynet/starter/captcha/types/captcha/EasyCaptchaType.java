package cn.jinynet.starter.captcha.types.captcha;

import lombok.Getter;

/**
 * 验证码类型枚举
 * <p>
 * 不直接依赖 EasyCaptcha 类，改用类名字符串解耦，使 EasyCaptcha 成为可选依赖。
 */
public enum EasyCaptchaType {

    /**
     * 算术
     */
    ARITHMETIC("com.wf.captcha.ArithmeticCaptcha"),

    /**
     * 中文
     */
    CHINESE("com.wf.captcha.ChineseCaptcha"),

    /**
     * 中文GIF
     */
    CHINESE_GIF("com.wf.captcha.ChineseGifCaptcha"),

    /**
     * GIF
     */
    GIF("com.wf.captcha.GifCaptcha"),

    /**
     * 特殊
     */
    SPEC("com.wf.captcha.SpecCaptcha"),
    ;

    @Getter
    private final String className;

    EasyCaptchaType(String className) {
        this.className = className;
    }

}