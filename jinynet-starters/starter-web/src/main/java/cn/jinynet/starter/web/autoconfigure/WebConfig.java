package cn.jinynet.starter.web.autoconfigure;

import cn.jinynet.starter.web.handler.SemicolonToArrayConverter;
import cn.jinynet.starter.web.resolver.CryptArgResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private CryptArgResolver cryptArgResolver;

    @Autowired
    private SemicolonToArrayConverter semicolonToArrayConverter;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(cryptArgResolver);
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(semicolonToArrayConverter);
    }
}
