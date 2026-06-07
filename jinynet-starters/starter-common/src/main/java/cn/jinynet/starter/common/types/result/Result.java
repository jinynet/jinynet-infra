package cn.jinynet.starter.common.types.result;

import cn.jinynet.starter.common.types.exception.*;
import cn.jinynet.starter.common.types.exception.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 结果返回类
 * <p>
 * 统一返回结果类，包含数据、错误码、提示信息
 *
 * @param <T> 数据类型
 * @author jinty
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> {
    /**
     * 错误码
     */
    private Integer code;
    /**
     * 提示信息
     */
    private String msg;

    /**
     * 数据
     */
    private T data;

    /**
     * 无数据的成功响应（如新增、删除、修改接口）
     */
    public static <T> Result<T> success() {
        return new Result<>(BaseBizCode.SUCCESS.getCode(), BaseBizCode.SUCCESS.getMsg(), null);
    }

    /**
     * 有数据的成功响应（如查询接口）
     *
     * @param data 数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(BaseBizCode.SUCCESS.getCode(), BaseBizCode.SUCCESS.getMsg(), data);
    }

    /**
     * 自定义提示信息的成功响应
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(BaseBizCode.SUCCESS.getCode(), msg, data);
    }
    public static Result<Void> success(String msg) {
        return new Result<>(BaseBizCode.SUCCESS.getCode(), msg, null);
    }
    /**
     * 系统异常响应
     */
    public static <T> Result<T> error() {
        return new Result<>(SysCode.SERVER_ERROR.getCode(), SysCode.SERVER_ERROR.getMsg(), null);
    }

    public static <T> Result<T> error(SysCode sysCode) {
        return new Result<>(sysCode.getCode(), sysCode.getMsg(), null);
    }

    public static <T> Result<T> error(SysException e) {
        return new Result<>(e.getCode(), e.getMessage(), null);
    }


    /**
     * 业务异常响应
     */
    public static <T> Result<T> fail(BizCode bizCode) {
        return new Result<>(bizCode.getCode(), bizCode.getMsg(), null);
    }

    public static <T> Result<T> fail(BizCode bizCode, String msg) {
        return new Result<>(bizCode.getCode(), msg, null);
    }

    public static <T> Result<T> fail(String msg) {
        return new Result<>(BaseBizCode.FAIL.getCode(), msg, null);
    }

    public static <T> Result<T> fail(BizException e) {
        return new Result<>(e.getCode(), e.getMessage(), null);
    }
}
