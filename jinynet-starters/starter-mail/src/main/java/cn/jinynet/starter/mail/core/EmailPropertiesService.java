package cn.jinynet.starter.mail.core;

import cn.jinynet.starter.mail.types.properties.EmailConfigProperties;
import cn.jinynet.starter.mail.types.properties.EmailProperties;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/**
 * 邮件配置Dao默认实现，读取配置文件
 *
 * @author jinty
 */
@RequiredArgsConstructor
public class EmailPropertiesService implements EmailConfigService {

    private final EmailProperties emailProperties;

    @Override
    public Optional<? extends EmailConfigProperties> findByIsDefaultTrue() {
        return Optional.ofNullable(emailProperties);
    }
}