package cn.jinynet.demo.auth.controller;

import cn.jinynet.starter.captcha.core.AbstractSliderCaptchaService;
import cn.jinynet.starter.captcha.types.captcha.SliderCaptcha;
import cn.jinynet.starter.captcha.types.exception.CaptchaException;
import cn.jinynet.starter.common.types.result.Result;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 验证码控制器
 *
 * @author jinty
 * @since 1.0
 */
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Resource
    private AbstractSliderCaptchaService sliderCaptchaService;

    /**
     * 获取滑动验证码
     *
     * @return 验证码
     */
    @GetMapping("/slider")
    @SentinelResource(value = "/captcha/slider", blockHandler = "handleSliderBlock")
    public Result<SliderCaptcha> getSliderCaptcha() {
        return Result.success(sliderCaptchaService.create());
    }

    /**
     * 验证滑动验证码
     *
     * @param id             验证码id
     * @param sliderPosition 滑块位置
     * @return 验证结果
     */
    @PostMapping("/slider/verify")
    public Result<Void> verifySliderCaptcha(@RequestParam String id,
                                            @RequestParam double sliderPosition) {
        try {
            sliderCaptchaService.validate(id, String.valueOf(sliderPosition));
        } catch (CaptchaException e) {
            return Result.fail(e);
        }
        return Result.success("验证成功");
    }

}
