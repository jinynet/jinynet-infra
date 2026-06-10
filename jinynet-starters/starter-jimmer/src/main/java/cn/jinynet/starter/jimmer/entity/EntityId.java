package cn.jinynet.starter.jimmer.entity;

import cn.jinynet.starter.jimmer.generator.SnowflakeIdGenerator;
import org.babyfish.jimmer.jackson.JsonConverter;
import org.babyfish.jimmer.jackson.LongToStringConverter;
import org.babyfish.jimmer.sql.Column;
import org.babyfish.jimmer.sql.GeneratedValue;
import org.babyfish.jimmer.sql.Id;
import org.babyfish.jimmer.sql.MappedSuperclass;

/**
 * 实体ID基类
 * <p>
 * 所有 Jimmer 实体需继承此接口，自动获得 Long 类型的主键 ID，
 * 使用雪花算法生成全局唯一 ID。
 *
 * @author jinty
 * @since 1.0
 */
@MappedSuperclass
public interface EntityId {

    /**
     * 实体主键ID
     */
    @Column(name = "id")
    @Id
    @GeneratedValue(generatorType = SnowflakeIdGenerator.class)
    @JsonConverter(LongToStringConverter.class)
    long id();
}
