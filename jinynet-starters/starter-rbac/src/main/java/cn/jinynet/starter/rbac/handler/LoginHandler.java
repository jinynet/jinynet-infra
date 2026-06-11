package cn.jinynet.starter.rbac.handler;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.jinynet.starter.rbac.types.LoginRequest;
import cn.jinynet.starter.rbac.types.SysUser;
import cn.jinynet.starter.rbac.types.TokenUser;
import cn.jinynet.starter.rbac.types.exception.AuthBizException;

/**
 * 登录处理器模板
 * <p>
 * 使用模板方法模式定义统一的登录流程。业务模块继承此类并实现
 * {@link #getMatchedUser(LoginRequest)} 即可。
 *
 * <h3>登录流程</h3>
 * <ol>
 *   <li>{@link #beforeLogin(LoginRequest)} — 前置处理（如验证码校验）</li>
 *   <li>{@link #getMatchedUser(LoginRequest)} — 获取匹配用户</li>
 *   <li>{@link #validAccountStatus(SysUser)} — 校验账号状态</li>
 *   <li>强制下线旧会话 → 执行登录 → 生成 Token → 存入会话</li>
 *   <li>{@link #afterLogin(SysUser, TokenUser)} — 后置处理（如记录登录日志）</li>
 * </ol>
 *
 * @param <T> 登录请求类型
 * @author jinty
 * @since 1.0
 */
public abstract class LoginHandler<T extends LoginRequest> {

    /**
     * 登录类型标识
     *
     * @return 登录类型标识
     */
    public abstract String loginTypeKey();

    /**
     * 前置处理（如验证码校验）
     * <p>
     * 默认空实现，子类可按需覆盖。
     *
     * @param loginRequest 登录请求
     */
    protected void beforeLogin(T loginRequest) {
    }

    /**
     * 获取匹配的登录账号信息
     * <p>
     * 子类必须实现，根据登录请求查找对应的用户。
     * 若未找到用户应抛出 {@link AuthBizException}。
     *
     * @param loginRequest 登录请求
     * @return 系统用户
     */
    protected abstract SysUser getMatchedUser(T loginRequest) throws AuthBizException;

    /**
     * 验证账号状态
     * <p>
     * 默认空实现，子类可按需覆盖（如检查是否禁用、是否过期）。
     * 状态异常应抛出 {@link AuthBizException}。
     *
     * @param sysUser 系统用户
     */
    protected void validAccountStatus(SysUser sysUser) throws AuthBizException {
    }

    /**
     * 后置处理（如记录登录日志、更新最后登录时间）
     * <p>
     * 默认空实现，子类可按需覆盖。
     *
     * @param sysUser   系统用户
     * @param tokenUser 令牌用户
     */
    protected void afterLogin(SysUser sysUser, TokenUser<?> tokenUser) {
    }

    /**
     * 执行登录
     *
     * @param loginRequest 登录请求
     * @return 令牌用户（含 token）
     */
    @SuppressWarnings("unchecked")
    public <U extends SysUser> TokenUser<U> login(T loginRequest, SaLoginParameter loginParameter) {
        // 1. 前置处理
        beforeLogin(loginRequest);

        // 2. 获取匹配用户
        SysUser sysUser = getMatchedUser(loginRequest);

        // 3. 校验账号状态
        validAccountStatus(sysUser);

        // 4. 强制下线旧会话
        StpUtil.logout(sysUser.id());

        // 5. 执行登录
        StpUtil.login(sysUser.id(), loginParameter);

        // 6. 获取 Token
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        // 7. 构建认证信息
        TokenUser<U> tokenUser = TokenUser.of((U) sysUser, tokenInfo.getTokenValue());

        // 8. 存入会话
        StpUtil.getSession().set("user", tokenUser);

        // 9. 后置处理
        afterLogin(sysUser, tokenUser);

        return tokenUser;
    }
}
