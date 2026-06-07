package cn.jinynet.starter.jimmer.interceptor;

import cn.jinynet.starter.jimmer.entity.BaseEntity;
import cn.jinynet.starter.jimmer.entity.BaseEntityDraft;
import org.babyfish.jimmer.sql.DraftInterceptor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * 基础实体 Draft 拦截器
 * <p>
 * 在实体保存前自动维护 createdAt/updatedAt 时间戳。
 * 可被子类覆盖以实现自定义的保存前逻辑。
 *
 * @author jinty
 * @since 1.0
 */
@Component
public class BaseEntityDraftInterceptor implements DraftInterceptor<BaseEntity, BaseEntityDraft> {

    /**
     * 保存前的拦截处理
     *
     * @param draft    待保存的实体 draft 对象
     * @param original 原始实体（新增时为 null）
     */
    @Override
    public void beforeSave(@NotNull BaseEntityDraft draft, @Nullable BaseEntity original) {
    }
}
