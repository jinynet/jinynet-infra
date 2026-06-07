package cn.jinynet.starter.jimmer.handler;

import cn.jinynet.starter.common.types.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.babyfish.jimmer.UnloadedException;
import org.babyfish.jimmer.sql.exception.SaveException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Jimmer 异常处理器
 * <p>
 * 统一处理 Jimmer ORM 框架抛出的各类异常，转换为 Result 统一响应格式。
 * 自动注册为全局异常处理器，业务模块无需重复定义。
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@RestControllerAdvice
public class JimmerExceptionHandler {

    /**
     * 处理未加载属性异常（UnloadedException）
     * <p>
     * 当访问未被 Fetcher 加载的关联属性时触发。
     */
    @ExceptionHandler(UnloadedException.class)
    public Result<Void> handleUnloadedException(UnloadedException e) {
        log.error("参数错误：{}", e.getMessage(), e);
        return Result.fail("参数错误");
    }

    /**
     * 处理保存异常（SaveException）
     * <p>
     * 当实体保存过程中发生常规错误时触发。
     */
    @ExceptionHandler(SaveException.class)
    public Result<Void> handleSaveException(SaveException e) {
        log.error("保存失败：{}", e.getMessage(), e);
        return Result.fail("保存失败");
    }

    /**
     * 处理唯一约束冲突异常
     * <p>
     * 当保存操作违反数据库唯一键约束时触发。
     */
    @ExceptionHandler(SaveException.NotUnique.class)
    public Result<Void> handleNeitherIdNorKey(SaveException.NotUnique e) {
        log.error("保存失败：{}", e.getMessage(), e);
        return Result.fail("保存失败：违法唯一性约束");
    }
}
