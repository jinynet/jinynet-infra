package cn.jinynet.starter.jimmer.generator;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import org.babyfish.jimmer.sql.meta.UserIdGenerator;

/**
 * 雪花算法 ID 生成器
 * <p>
 * 使用 Hutool 的 Snowflake 实现，为 Jimmer 实体生成全局唯一的 Long 类型主键。
 *
 * @author jinty
 * @since 1.0
 */
public class SnowflakeIdGenerator implements UserIdGenerator<Long> {

    /**
     * 生成实体主键ID
     *
     * @param entityType 实体类型
     * @return 雪花算法生成的唯一ID
     */
    @Override
    public Long generate(Class<?> entityType) {
        Snowflake snowflake = IdUtil.getSnowflake();
        return snowflake.nextId();
    }
}
