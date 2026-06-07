package cn.jinynet.starter.jimmer.entity;

import org.babyfish.jimmer.sql.Column;
import org.babyfish.jimmer.sql.MappedSuperclass;

import java.time.LocalDateTime;

/**
 * 基础实体接口
 * <p>
 * 提供创建时间和更新时间字段，所有业务实体需继承此接口。
 * 配合 {@link cn.jinynet.starter.jimmer.interceptor.BaseEntityDraftInterceptor} 自动维护时间戳。
 *
 * @author jinty
 * @since 1.0
 */
@MappedSuperclass
public interface BaseEntity {

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    LocalDateTime createdAt();

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    LocalDateTime updatedAt();
}
