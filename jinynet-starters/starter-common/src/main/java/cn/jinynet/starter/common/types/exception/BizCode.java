package cn.jinynet.starter.common.types.exception;

/**
 * Jinynet 业务状态码
 * <p>
 * 所有业务模块共用的错误码，实现 {@link BizCode} 接口。
 *
 * @author jinty
 * @since 1.0
 */
public interface BizCode {

    Integer getCode();

    String getMsg();
}
