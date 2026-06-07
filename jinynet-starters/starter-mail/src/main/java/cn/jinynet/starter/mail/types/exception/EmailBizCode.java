package cn.jinynet.starter.mail.types.exception;

import cn.jinynet.starter.common.types.exception.BizCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 邮件异常码
 * <p>
 * 邮件发送异常错误码，错误码范围：1200-1299
 *
 * @author jinty
 */
@Getter
@AllArgsConstructor
public enum EmailBizCode implements BizCode {

    /**
     * 邮件发送失败，可能是邮件服务器配置错误，请检查邮件服务器配置
     */
    SEND_FAIL(10700, "邮件发送失败", "邮件发送失败，请检查邮件服务器配置"),

    /**
     * 邮件模板未找到，请检查邮件模板路径
     */
    TEMPLATE_NOT_FOUND(10701, "邮件发送失败", "邮件模板未找到，请检查邮件模板路径"),

    /**
     * 邮件模板渲染失败，请检查邮件模板路径
     */
    TEMPLATE_RENDER_FAIL(10702, "邮件发送失败", "邮件模板渲染失败，请检查邮件模板路径"),

    /**
     * 邮件配置未找到，请检查邮件配置
     */
    CONFIG_NOT_FOUND(10703, "邮件发送失败", "邮件配置未找到，请检查邮件配置"),

    /**
     * 邮件地址无效
     */
    INVALID_EMAIL(10704, "无效的邮件地址", "无效的邮件地址");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 提示信息
     */
    private final String msg;

    /**
     * 错误日志信息
     */
    private final String logMsg;
}
