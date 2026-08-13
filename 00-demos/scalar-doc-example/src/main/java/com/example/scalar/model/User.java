package com.example.scalar.model;

import com.example.apt.annotation.ApiModel;

import java.math.BigDecimal;

/**
 * 用户实体
 * <p>
 * 表示系统中的用户信息，包含基本资料和账户状态。
 *
 * @author example
 */
@ApiModel("default")
public class User {

    /** 用户 ID，由系统自动生成 */
    private Long id;

    /** 用户名，唯一标识 */
    private String name;

    /** 邮箱地址 */
    private String email;

    /** 年龄 */
    private Integer age;

    /** 账户余额 */
    private BigDecimal balance;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
