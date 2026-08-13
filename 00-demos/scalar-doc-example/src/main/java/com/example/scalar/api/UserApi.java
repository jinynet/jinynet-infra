package com.example.scalar.api;

import com.example.apt.annotation.Api;
import com.example.scalar.model.User;
import com.example.scalar.store.InMemoryStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理 API
 * <p>
 * 提供用户的增删改查接口，支持分页查询和按条件搜索。
 * 所有接口返回 JSON 格式数据。
 *
 * <p>支持的接口：
 * <ul>
 *   <li>创建用户</li>
 *   <li>根据 ID 查询用户</li>
 *   <li>分页查询用户列表</li>
 *   <li>更新用户信息</li>
 *   <li>删除用户</li>
 * </ul>
 *
 * @author example
 * @since 1.0
 */
@Api("default")
@RestController
@RequestMapping("/users")
public class UserApi {

    private final InMemoryStore store;

    public UserApi(InMemoryStore store) {
        this.store = store;
    }

    /**
     * 创建新用户
     * <p>
     * 根据传入的用户信息创建新用户，返回创建后的完整用户对象（包含自动生成的 ID）。
     * 如果用户名已存在，返回 400 错误。
     *
     * @param user 用户信息，不能为 null
     * @return 创建成功的用户对象，包含分配的 ID
     * @throws IllegalArgumentException 用户名已存在时抛出
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            User created = store.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID，必须为正整数
     * @return 用户对象，如果不存在则返回 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = store.getUser(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 分页查询用户列表
     * <p>
     * 支持按用户名或邮箱模糊搜索，结果按 ID 升序排列。
     *
     * @param page    页码，从 1 开始
     * @param size    每页大小，最大 100
     * @param keyword 搜索关键词，可选参数，为 null 时查询全部
     * @return 用户列表，不会返回 null
     */
    @GetMapping
    public List<User> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword
    ) {
        return store.listUsers(page, size, keyword);
    }

    /**
     * 更新用户信息
     * <p>
     * 根据 ID 更新用户信息，所有字段都会被覆盖。
     * 如果用户不存在，返回 404。
     *
     * @param id   用户 ID
     * @param user 需要更新的用户信息
     * @return 更新后的用户对象
     * @throws IllegalArgumentException 用户不存在时抛出
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            User updated = store.updateUser(id, user);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除用户
     * <p>
     * 根据 ID 删除用户，删除后不可恢复。
     *
     * @param id 用户 ID
     * @return 删除成功返回 204，用户不存在返回 404
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (store.deleteUser(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
