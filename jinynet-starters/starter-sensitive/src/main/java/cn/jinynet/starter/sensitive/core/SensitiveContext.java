package cn.jinynet.starter.sensitive.core;

import cn.jinynet.starter.sensitive.types.SensitiveModeEnum;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 敏感数据处理上下文
 *
 * @author jinty
 * @since 1.0
 */
@Data
public class SensitiveContext {
    /**
     * 业务类型标识
     */
    private String bizType;
    /**
     * 业务ID
     */
    private String bizId;

    /**
     * 敏感数据处理模式
     */
    private SensitiveModeEnum mode;

    /**
     * 敏感数据类型
     */
    private SensitiveTypeEnum type;

    /**
     * 扩展参数
     */
    private Map<String, Object> params = new HashMap<>();

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人IP
     */
    private String clientIp;
}
