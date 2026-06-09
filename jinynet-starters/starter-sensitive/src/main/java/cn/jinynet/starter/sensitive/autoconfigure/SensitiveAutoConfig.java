package cn.jinynet.starter.sensitive.autoconfigure;

import cn.jinynet.starter.sensitive.core.SensitiveAspect;
import cn.jinynet.starter.sensitive.core.SensitiveHandlerFactory;
import cn.jinynet.starter.sensitive.handler.DefaultIdCardHandler;
import cn.jinynet.starter.sensitive.handler.DefaultPhoneHandler;
import cn.jinynet.starter.sensitive.spi.LogHandler;
import cn.jinynet.starter.sensitive.spi.PermissionHandler;
import cn.jinynet.starter.sensitive.spi.SensitiveFieldCache;
import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.spi.impl.*;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 敏感数据自动配置
 *
 * @author jinty
 * @since 1.0
 */
@AutoConfiguration
public class SensitiveAutoConfig {
    @Bean
    @ConditionalOnMissingBean
    public SensitiveHandlerFactory sensitiveHandlerFactory(List<SensitiveHandler> handlers) {
        Map<SensitiveTypeEnum, SensitiveHandler> defaultHandlers = new HashMap<>();
        defaultHandlers.put(SensitiveTypeEnum.PHONE, new DefaultPhoneHandler());
        defaultHandlers.put(SensitiveTypeEnum.ID_CARD, new DefaultIdCardHandler());
        defaultHandlers.put(SensitiveTypeEnum.EMAIL, new DefaultEmailHandler());
        defaultHandlers.put(SensitiveTypeEnum.REAL_NAME, new DefaultRealNameHandler());
        defaultHandlers.put(SensitiveTypeEnum.BANK_CARD, new DefaultBankCardHandler());

        SensitiveHandlerFactory factory = new SensitiveHandlerFactory(defaultHandlers);
        // 注册所有自定义处理器
        factory.registerCustomHandlers(handlers);

        return factory;
    }

    @Bean
    @ConditionalOnMissingBean
    public PermissionHandler permissionHandler() {
        return context -> true; // 默认允许查看所有明文
    }

    @Bean
    @ConditionalOnMissingBean
    public LogHandler logHandler() {
        return new DefaultLogHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public SensitiveFieldCache sensitiveFieldCache() {
        return new DefaultSensitiveFieldCache();
    }

    @Bean
    @ConditionalOnMissingBean
    public SensitiveAspect sensitiveAspect(
            SensitiveHandlerFactory factory,
            PermissionHandler permissionHandler,
            LogHandler logHandler,
            SensitiveFieldCache cache) {
        return new SensitiveAspect(factory, permissionHandler, logHandler, cache);
    }

}
