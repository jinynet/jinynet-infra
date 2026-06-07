package cn.jinynet.starter.web.handler;

import cn.jinynet.starter.common.types.exception.BizException;
import cn.jinynet.starter.common.types.exception.SysCode;
import cn.jinynet.starter.common.types.exception.SysException;
import cn.jinynet.starter.common.types.result.Result;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 系统异常处理
     *
     * @param e 系统异常
     */
    @ExceptionHandler(SysException.class)
    public Result<Void> handleSysException(SysException e) {
        log.error("系统异常：{} {}", e.getMessage(), e.getDetailMessage(), e);
        return Result.error(e);
    }

    /**
     * 业务异常处理
     *
     * @param e 业务异常
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e) {
        logBizException(e);
        return Result.fail(e);
    }

    /**
     * 资源未找到异常处理
     *
     * @param e 资源未找到异常
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFoundException(NoResourceFoundException e) {
        log.error("资源未找到：{}", e.getMessage(), e);
        return Result.error(SysCode.NOT_FOUND);
    }

    /**
     * 请求方法不支持异常处理
     *
     * @param e 请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.error("请求方法不支持：{}", e.getMessage(), e);
        return Result.error(SysCode.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("参数错误：{}", e.getMessage(), e);
        return Result.fail("参数错误");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        Throwable rootCause = e.getRootCause();
        if (rootCause instanceof InvalidFormatException invalidFormatException) {
            log.error("参数格式错误：字段={}，传入值={}，预期类型={}",
                    invalidFormatException.getPath().getFirst().getFieldName(),
                    invalidFormatException.getValue(),
                    invalidFormatException.getTargetType().getSimpleName(),
                    invalidFormatException);
            return Result.fail("参数格式错误：" + invalidFormatException.getPath().getFirst().getFieldName() + "格式不正确");
        }
        log.error("参数格式错误：{}", e.getMessage(), e);
        return Result.fail("参数格式错误");
    }

    @ExceptionHandler(ValidationException.class)
    public Result<Void> handleValidationException(ValidationException e) {
        Throwable cause = e.getCause();
        if (cause instanceof BizException bizException) {
            logBizException(bizException);
            return Result.fail(bizException);
        }
        return Result.fail("参数内容无效");
    }

    /**
     * 兜底：全局异常处理
     *
     * @param e 异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("未知异常：{}", e.getMessage(), e);
        return Result.error();
    }

    private void logBizException(BizException e) {
        if (e.getCode() != null && e.getCode() < 20000) {
            log.error("基础业务异常：{}, {}", e.getCode(), e.getMessage());
        } else {
            log.debug("业务异常：{} {}", e.getCode(), e.getMessage(), e);
        }
    }
}
