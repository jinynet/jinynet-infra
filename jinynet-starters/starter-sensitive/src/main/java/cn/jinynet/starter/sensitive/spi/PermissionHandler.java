package cn.jinynet.starter.sensitive.spi;

import cn.jinynet.starter.sensitive.core.SensitiveContext;

/**
 * 权限检查扩展
 *
 * @author jinty
 * @since 1.0
 */
@FunctionalInterface
public interface PermissionHandler {
    /**
     * 是否有权限
     *
     * @param context 上下文
     * @return true:有权限
     */
     boolean hasPermission(SensitiveContext context);
}
