package cn.jinynet.demo.auth.controller;

import cn.jinynet.demo.auth.types.NacosConfigInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试接口
 *
 * @author jinty
 * @since 1.0
 */
@RestController
@RequestMapping("/test")
public class TestController {
    @Autowired
    private NacosConfigInfo nacosConfigInfo;

    @GetMapping("/nacos/bean")
    public Map<String, String> getConfigInfo() {
        Map<String, String> result = new HashMap<>();
        result.put("serverAddr", nacosConfigInfo.getServerAddr());
        result.put("prefix", nacosConfigInfo.getPrefix());
        result.put("group", nacosConfigInfo.getGroup());
        result.put("namespace", nacosConfigInfo.getNamespace());
        return result;
    }
}
