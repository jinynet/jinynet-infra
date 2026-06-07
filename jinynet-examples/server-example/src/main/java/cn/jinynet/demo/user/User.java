package cn.jinynet.demo.user;

import cn.jinynet.starter.jimmer.convertor.EmailDesensitizer;
import cn.jinynet.starter.jimmer.generator.SnowflakeIdGenerator;
import jakarta.validation.constraints.NotEmpty;
import org.babyfish.jimmer.jackson.JsonConverter;
import org.babyfish.jimmer.sql.*;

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
public interface User {
    @Id
    @GeneratedValue(generatorType = SnowflakeIdGenerator.class)
    long id();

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


    String role();

    /**
     * 年龄
     */
    Integer age();

    LocalDateTime createdAt();

    LocalDateTime updatedAt();
}
