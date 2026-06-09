package cn.jinynet.starter.rbac.types;

import java.io.Serializable;

/**
 * 系统用户标识接口
 * <p>
 * 业务模块的用户实体需实现此接口，以便 {@link cn.jinynet.starter.rbac.handler.LoginHandler}
 * 进行统一的登录状态管理。
 *
 * @author jinty
 * @since 1.0
 */
public interface SysUser extends Serializable {

    /**
     * 用户唯一标识
     */
    Object id();

    /**
     * 账号是否启用
     */
    boolean isEnabled();

    /**
     * 账号
     */
    String username();
}
