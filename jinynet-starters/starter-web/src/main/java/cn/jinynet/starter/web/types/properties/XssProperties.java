package cn.jinynet.starter.web.types.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;


/**
 * Xss防护配置
 *
 * @author jinty
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".xss")
public class XssProperties {
    /**
     * 是否启用XSS防护
     */
    private boolean enable = true;

    /**
     * 需要排除的路径
     */
    private List<String> excludePaths = new ArrayList<>();
}
