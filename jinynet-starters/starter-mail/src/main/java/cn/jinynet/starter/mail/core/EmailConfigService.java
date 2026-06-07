package cn.jinynet.starter.mail.core;

import cn.jinynet.starter.mail.types.properties.EmailConfigProperties;

import java.util.Optional;

/**
 * 获取邮件默认配置接口
 *
 * @author jinty
 */
public interface EmailConfigService {
    Optional<? extends EmailConfigProperties> findByIsDefaultTrue();
}
