package com.example.scalar.model;

import com.example.apt.annotation.ApiModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 * <p>
 * 表示用户提交的订单信息，包含商品详情和订单状态。
 *
 * @author example
 */
@ApiModel("default")
public class Order {

    /** 订单 ID，由系统自动生成 */
    private Long id;

    /** 下单用户 ID */
    private Long userId;

    /** 商品名称 */
    private String product;

    /** 购买数量 */
    private Integer quantity;

    /** 订单总金额 */
    private BigDecimal amount;

    /** 订单状态：PENDING / CONFIRMED / SHIPPED / DELIVERED / CANCELLED */
    private String status;

    /** 下单时间 */
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
