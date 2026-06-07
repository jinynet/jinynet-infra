package cn.jinynet.starter.common.types.exception;

import lombok.Getter;

/**
 * 业务可预知异常
 * <p>
 * 业务层面的可预知异常（如参数错误、余额不足、权限拒绝），属于可控异常，需明确错误码 + 提示文案，前端可直接展示给用户
 *
 * @author jinty
 */
public class BizException extends RuntimeException {

    /**
     * 业务状态码
     */
    @Getter
    private final Integer code;

    /**
     * 传入业务状态码枚举（推荐，标准化）
     *
     * @param bizCode 业务状态码枚举
     */
    public BizException(BizCode bizCode) {
        super(bizCode.getMsg());
        this.code = bizCode.getCode();
    }



    /**
     * 自定义码值 + 提示信息（特殊场景使用）
     *
     * @param bizCode 业务状态码枚举
     * @param msg  提示信息
     */
    public BizException(BizCode bizCode, String msg) {
        super(msg);
        this.code = bizCode.getCode();
    }

    /**
     * 定义提示信息（复用默认业务码，快捷使用）
     *
     * @param msg 提示信息
     */
    public BizException(String msg) {
        super(msg);
        this.code = BaseBizCode.FAIL.getCode();
    }

    public static void throwIf(boolean condition, BizCode bizCode) {
        if (condition) {
            throw new BizException(bizCode);
        }
    }
    public static void throwIf(boolean condition, BizCode bizCode, String msg) {
        if (condition) {
            throw new BizException(bizCode, msg);
        }
    }
}
