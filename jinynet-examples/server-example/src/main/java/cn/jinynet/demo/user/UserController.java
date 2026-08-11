package cn.jinynet.demo.user;

import cn.jinynet.demo.user.dto.UserFrom;
import cn.jinynet.demo.user.dto.UserFromWithoutPassword;
import cn.jinynet.demo.user.dto.UserSpecification;
import cn.jinynet.demo.user.dto.UserView;
import cn.jinynet.starter.common.types.request.PageRequest;
import cn.jinynet.starter.common.types.result.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.babyfish.jimmer.Page;
import org.babyfish.jimmer.client.meta.Api;
import org.babyfish.jimmer.sql.JSqlClient;
import org.babyfish.jimmer.sql.ast.mutation.SaveMode;
import org.babyfish.jimmer.sql.ast.mutation.SimpleSaveResult;
import org.babyfish.jimmer.sql.ast.query.Order;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@Api({"user", "auth"})
@RestController
@RequestMapping("/users")
public class UserController {
    @Resource
    private JSqlClient sqlClient;

    /**
     * 用户列表
     *
     * @param sc          查询条件
     * @param pageRequest 分页参数
     * @return 用户列表
     */
    @GetMapping
    public Result<Page<UserView>> userlist(UserSpecification sc, PageRequest pageRequest) {
        // 下面应在service层实现具体逻辑，这里为方便展示内容
        var table = UserTable.$;
        var orders = pageRequest.order() ?
                Order.makeOrders(table, pageRequest.getOrderBy()) : Order.makeOrders(table, "createdAt desc");

        return Result.success(sqlClient.createQuery(table)
                .where(sc)
                .orderBy(orders)
                .select(table.fetch(UserView.class))
                .fetchPage(pageRequest.getPageIndex(), pageRequest.getPageSize()));
    }

    /**
     * 创建用户
     *
     * @param user 用户信息
     * @return 是否创建成功
     */
    @PostMapping
    public Result<Boolean> createUser(@RequestBody UserFrom user) {
        var newUser = UserDraft.$.produce(user.toEntity(), draft -> {
            var password = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8().encode(user.getPassword());
            draft.setPassword(password);
        });
        return Result.success(sqlClient.save(newUser).isModified());
    }

    /**
     * 用户详情
     *
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/{id}")
    public Result<UserView> userView(@PathVariable long id) {
        return Result.success(sqlClient.findById(UserView.class, id));
    }

    /**
     * 更新用户
     *
     * @param id   用户ID
     * @param user 用户信息
     * @return 是否更新成功
     */
    @PostMapping("/{id}")
    public Result<Integer> updateUser(@PathVariable long id, @RequestBody UserFromWithoutPassword user) {
        User produce = UserDraft.$.produce(user.toEntityById(id), draft -> {
        });
        SimpleSaveResult<User> result = sqlClient.saveCommand(produce).setMode(SaveMode.UPDATE_ONLY)
                .execute();
        User modifiedEntity = result.getModifiedEntity();
        log.info(modifiedEntity.idCard());
        return Result.success(result.getAffectedRowCount(User.class));
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 受影响行数
     */
    @DeleteMapping("/{id}")
    public Result<Integer> deleteUser(@PathVariable long id) {
        return Result.success(sqlClient.deleteById(User.class, id).getTotalAffectedRowCount());
    }

}
