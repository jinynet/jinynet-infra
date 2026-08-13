package com.example.scalar.store;

import com.example.scalar.model.Order;
import com.example.scalar.model.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存数据存储
 * <p>
 * 使用 ConcurrentHashMap 模拟数据库，提供用户和订单的 CRUD 操作。
 * 数据在应用重启后会丢失，仅用于演示。
 *
 * @author example
 */
@Component
public class InMemoryStore {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong userIdSeq = new AtomicLong(1);

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong orderIdSeq = new AtomicLong(1);

    public InMemoryStore() {
        // 初始化示例数据
        User u1 = new User();
        u1.setId(userIdSeq.getAndIncrement());
        u1.setName("张三");
        u1.setEmail("zhangsan@example.com");
        u1.setAge(28);
        u1.setBalance(new BigDecimal("1000.00"));
        users.put(u1.getId(), u1);

        User u2 = new User();
        u2.setId(userIdSeq.getAndIncrement());
        u2.setName("李四");
        u2.setEmail("lisi@example.com");
        u2.setAge(35);
        u2.setBalance(new BigDecimal("2500.50"));
        users.put(u2.getId(), u2);

        Order o1 = new Order();
        o1.setId(orderIdSeq.getAndIncrement());
        o1.setUserId(u1.getId());
        o1.setProduct("Java 编程思想");
        o1.setQuantity(1);
        o1.setAmount(new BigDecimal("89.00"));
        o1.setStatus("CONFIRMED");
        o1.setCreatedAt(LocalDateTime.now());
        orders.put(o1.getId(), o1);
    }

    // ==================== User ====================

    public User createUser(User user) {
        if (users.values().stream().anyMatch(u -> u.getName().equals(user.getName()))) {
            throw new IllegalArgumentException("用户名已存在: " + user.getName());
        }
        user.setId(userIdSeq.getAndIncrement());
        users.put(user.getId(), user);
        return user;
    }

    public User getUser(Long id) {
        return users.get(id);
    }

    public List<User> listUsers(int page, int size, String keyword) {
        return users.values().stream()
                .filter(u -> keyword == null || keyword.isEmpty()
                        || u.getName().contains(keyword) || u.getEmail().contains(keyword))
                .skip((long) (page - 1) * size)
                .limit(size)
                .toList();
    }

    public User updateUser(Long id, User user) {
        if (!users.containsKey(id)) {
            throw new IllegalArgumentException("用户不存在: " + id);
        }
        user.setId(id);
        users.put(id, user);
        return user;
    }

    public boolean deleteUser(Long id) {
        return users.remove(id) != null;
    }

    // ==================== Order ====================

    public Order createOrder(Order order) {
        if (!users.containsKey(order.getUserId())) {
            throw new IllegalArgumentException("用户不存在: " + order.getUserId());
        }
        order.setId(orderIdSeq.getAndIncrement());
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        order.setCreatedAt(LocalDateTime.now());
        orders.put(order.getId(), order);
        return order;
    }

    public Order getOrder(Long id) {
        return orders.get(id);
    }

    public List<Order> listOrders(int page, int size, String status) {
        return orders.values().stream()
                .filter(o -> status == null || status.isEmpty() || o.getStatus().equals(status))
                .skip((long) (page - 1) * size)
                .limit(size)
                .toList();
    }

    public Order updateOrder(Long id, Order order) {
        if (!orders.containsKey(id)) {
            throw new IllegalArgumentException("订单不存在: " + id);
        }
        order.setId(id);
        orders.put(id, order);
        return order;
    }

    public boolean deleteOrder(Long id) {
        return orders.remove(id) != null;
    }
}
