package cn.jinynet.starter.log.types;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志模型
 * <p>
 * 包含通用日志字段+Spring请求信息占位字段，兼容纯Java/Spring双环境
 *
 * @author jinty
 */
public class OperateLog implements Serializable {
    /**
     * 序列化版本号
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 链路追踪ID
     */
    private String traceId;

    /**
     * 操作模块名称
     */
    private String module;

    /**
     * 操作类型
     */
    private String type;

    /**
     * 操作详细描述
     */
    private String desc;

    /**
     * 操作人账号/标识
     */
    private String operator;

    /**
     * 操作来源IP地址
     */
    private String ip;

    /**
     * 操作执行时间
     */
    private LocalDateTime operateTime;

    /**
     * 操作执行结果：true-成功，false-失败
     */
    private Boolean success;

    /**
     * 操作失败时的错误信息
     */
    private String errorMsg;

    /**
     * Spring环境专属-请求URL地址，如：/blog/add
     */
    private String requestUrl;

    /**
     * Spring环境专属-请求方式，如：GET、POST、PUT、DELETE
     */
    private String requestMethod;

    /**
     * Spring环境专属-请求头信息，JSON格式字符串
     */
    private String requestHeaders;

    /**
     * Spring环境专属-请求参数信息，JSON格式字符串（兼容GET/POST）
     */
    private String requestParams;
}
