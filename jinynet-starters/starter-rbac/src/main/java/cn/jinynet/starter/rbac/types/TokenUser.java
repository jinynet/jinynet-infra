package cn.jinynet.starter.rbac.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 已认证的令牌用户
 * <p>
 * 登录成功后返回的认证信息，包含用户基本信息和访问令牌。
 *
 * @param <T> 用户实体类型
 * @author jinty
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenUser<T extends SysUser> implements Serializable {

    /**
     * 用户ID
     */
    private Object id;

    /**
     * 用户信息
     */
    private T user;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 构建 TokenUser
     *
     * @param sysUser 系统用户
     * @param token   访问令牌
     * @param <T>     用户类型
     * @return TokenUser
     */
    public static <T extends SysUser> TokenUser<T> of(T sysUser, String token) {
        return new TokenUser<>(sysUser.id(), sysUser, token);
    }
}
