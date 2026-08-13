package com.example.scalar.api;

import com.example.apt.annotation.Api;
import com.example.scalar.model.Order;
import com.example.scalar.store.InMemoryStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单管理 API
 * <p>
 * 提供订单的创建、查询、修改和删除功能。
 * 订单创建时会自动校验用户是否存在。
 *
 * <p>订单状态流转：
 * <ul>
 *   <li>PENDING → 待确认</li>
 *   <li>CONFIRMED → 已确认</li>
 *   <li>SHIPPED → 已发货</li>
 *   <li>DELIVERED → 已送达</li>
 *   <li>CANCELLED → 已取消</li>
 * </ul>
 *
 * @author example
 * @since 1.0
 */
@Api("default")
@RestController
@RequestMapping("/orders")
public class OrderApi {

    private final InMemoryStore store;

    public OrderApi(InMemoryStore store) {
        this.store = store;
    }

    /**
     * 创建新订单
     * <p>
     * 根据传入的订单信息创建新订单，系统会自动生成订单 ID 和下单时间。
     * 创建前会校验用户 ID 是否存在，不存在则返回 400 错误。
     *
     * @param order 订单信息，不能为 null
     * @return 创建成功的订单对象，包含分配的 ID 和下单时间
     * @throws IllegalArgumentException 用户不存在时抛出
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        try {
            Order created = store.createOrder(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据 ID 查询订单
     *
     * @param id 订单 ID，必须为正整数
     * @return 订单对象，如果不存在则返回 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = store.getOrder(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    /**
     * 分页查询订单列表
     * <p>
     * 支持按订单状态筛选，结果按订单 ID 升序排列。
     *
     * @param page   页码，从 1 开始
     * @param size   每页大小，最大 100
     * @param status 订单状态筛选，可选参数，为 null 时查询全部
     * @return 订单列表，不会返回 null
     */
    @GetMapping
    public List<Order> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status
    ) {
        return store.listOrders(page, size, status);
    }

    /**
     * 更新订单信息
     * <p>
     * 根据 ID 更新订单信息，可用于修改商品、数量或状态。
     * 如果订单不存在，返回 404。
     *
     * @param id    订单 ID
     * @param order 需要更新的订单信息
     * @return 更新后的订单对象
     * @throws IllegalArgumentException 订单不存在时抛出
     */
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        try {
            Order updated = store.updateOrder(id, order);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除订单
     * <p>
     * 根据 ID 删除订单，删除后不可恢复。
     *
     * @param id 订单 ID
     * @return 删除成功返回 204，订单不存在返回 404
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (store.deleteOrder(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
