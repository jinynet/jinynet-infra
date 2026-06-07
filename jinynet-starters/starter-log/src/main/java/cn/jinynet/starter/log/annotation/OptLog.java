package cn.jinynet.starter.log.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * <p>
 * 用于标注操作日志，如：新增用户、修改用户、删除用户、查询用户列表
 *
 * @author jinty
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OptLog {
    /**
     * 操作模块名称，如：用户管理、博客管理、商品管理
     *
     * @return java.lang.String 模块名称
     */
    String module() default "";

    /**
     * 操作类型，推荐使用LogConstant中定义的常量，如：新增、修改、删除、查询
     *
     * @return java.lang.String 操作类型
     */
    String type() default "";

    /**
     * 操作详细描述，如：新增用户信息、分页查询博客列表
     *
     * @return java.lang.String 操作描述
     */
    String desc() default "";
}
