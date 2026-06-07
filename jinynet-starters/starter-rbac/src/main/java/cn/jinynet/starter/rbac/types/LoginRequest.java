package cn.jinynet.starter.rbac.types;

/**
 * 登录请求基类
 * <p>
 * 所有登录请求 DTO 需实现此接口，提供登录类型标识。
 * 配合 {@link cn.jinynet.starter.rbac.handler.LoginHandler} 使用。
 *
 * @author jinty
 * @since 1.0
 */
public interface LoginRequest {

    /**
     * 获取登录类型
     *
     * @return 登录类型标识
     */
    String loginType();
}
