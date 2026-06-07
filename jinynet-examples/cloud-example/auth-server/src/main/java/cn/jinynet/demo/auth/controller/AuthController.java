package cn.jinynet.demo.auth.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证服务
 *
 * @author jinty
 * @since 1.0
 */
@RestController
@RequestMapping("/auth")
public class AuthController {



    @GetMapping("/login")
    @SentinelResource(value = "/auth/login", blockHandler = "handleLoginBlock")
    public String login(@RequestParam String username) {
        return "登录成功，用户：" + username;
    }

    public String handleLoginBlock(String username, Throwable ex) {
        return "登录接口限流中，请稍后重试";
    }

    @GetMapping("/register")
    @SentinelResource(value = "/auth/register", blockHandler = "handleRegisterBlock")
    public String register(@RequestParam String username) {
        return "注册成功，用户：" + username;
    }

    public String handleRegisterBlock(String username, Throwable ex) {
        return "注册接口限流中，请稍后重试";
    }

    @GetMapping("/test")
    public String test() {
        return "测试接口正常";
    }
}