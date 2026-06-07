package cn.jinynet.starter.rbac.autoconfigure;

import cn.jinynet.starter.rbac.handler.SaTokenExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * RBAC 基础设施自动配置类
 * <p>
 * 自动注册：
 * <ul>
 *   <li>{@link SaTokenExceptionHandler} — Sa-Token 统一异常处理</li>
 * </ul>
 * <p>
 * {@link cn.jinynet.starter.rbac.handler.LoginHandler} 为抽象模板类，
 * 由业务模块自行继承实现，无需在此注册。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
public class RbacAutoConfiguration {

    /**
     * 配置 Sa-Token 异常处理器
     */
    @Bean
    @ConditionalOnMissingBean
    public SaTokenExceptionHandler saTokenExceptionHandler() {
        log.debug("Sa-Token 异常处理器");
        return new SaTokenExceptionHandler();
    }
}
