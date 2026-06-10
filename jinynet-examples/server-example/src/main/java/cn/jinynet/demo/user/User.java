package cn.jinynet.demo.user;

import cn.jinynet.starter.jimmer.convertor.EmailDesensitizer;
import cn.jinynet.starter.jimmer.entity.EntityId;
import cn.jinynet.starter.sensitive.annotation.SensitiveJson;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import org.babyfish.jimmer.jackson.JsonConverter;
import org.babyfish.jimmer.sql.Column;
import org.babyfish.jimmer.sql.Entity;
import org.babyfish.jimmer.sql.Key;
import org.babyfish.jimmer.sql.Table;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;

/**
 * 用户表
 * 表名使用了 PostgreSQL 的保留关键字 user
 * 需要给表名添加双引号转义，或者修改表名为非保留关键字。推荐使用双引号转义的方式：
 *
 * @author jinty
 * @since 1.0
 */
@Entity
@Table(name = "\"user\"")
public interface User extends EntityId {
    /**
     * 用户名
     */
    @Key
    @NotEmpty
    String username();

    /**
     * 密码
     */
    @NotEmpty
    String password();

    /**
     * 邮箱
     */
    @JsonConverter(EmailDesensitizer.class)
    String email();

    /**
     * 身份证号码
     */
    @Nullable
    @Column(name = "id_card")
    @SensitiveJson(type = SensitiveTypeEnum.ID_CARD, handler = MyIDCardDesensitizer.class)
    String idCard();


    String role();

    /**
     * 年龄
     */
    Integer age();

    LocalDateTime createdAt();

    LocalDateTime updatedAt();
}
