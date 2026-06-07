package cn.jinynet.starter.common.types.exception;

import lombok.Getter;

/**
 * 系统不可预知异常
 * <p>
 * 系统层面的不可预知异常（如数据库连接失败、空指针、第三方服务熔断），属于不可控异常，需屏蔽底层敏感信息，前端仅展示通用提示，底层记录完整堆栈用于排查
 *
 * @author jinty
 */
public class SysException extends RuntimeException {

    /**
     * 系统状态码
     */
    @Getter
    private final Integer code;

    /**
     * 系统提示信息
     */
    @Getter
    private final String message;

    /**
     * 传入系统状态码枚举（推荐，标准化）
     *
     * @param sysCode 系统状态码枚举
     */
    public SysException(SysCode sysCode) {
        super();
        this.code = sysCode.getCode();
        this.message = sysCode.getMsg();
    }

    /**
     * 传入系统状态码枚举+异常原因（便于日志排查）
     *
     * @param sysCode 系统状态码枚举
     * @param cause   异常原因
     */
    public SysException(SysCode sysCode, Throwable cause) {
        super(cause);
        this.code = sysCode.getCode();
        this.message = sysCode.getMsg();
    }

    /**
     * 自定义码值 + 提示信息（特殊场景）
     *
     * @param code  自定义码值
     * @param detailMsg   提示信息
     */
    public SysException(SysCode code, String detailMsg) {
        super(detailMsg);
        this.code = code.getCode();
        this.message = code.getMsg();
    }

    public String getDetailMessage() {
        return super.getMessage();
    }

    public static void throwIf(boolean condition, SysCode sysCode) {
        if (condition) {
            throw new SysException(sysCode);
        }

    }
}
