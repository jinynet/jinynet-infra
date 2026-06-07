package cn.jinynet.starter.rbac.validator;

/**
 * 数据权限校验服务
 *
 * @author jinty
 */
public interface DataAuthService {

    void checkAuth(Object data);
}
