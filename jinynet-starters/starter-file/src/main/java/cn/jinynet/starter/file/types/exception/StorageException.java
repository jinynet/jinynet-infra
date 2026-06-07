package cn.jinynet.starter.file.types.exception;

import cn.jinynet.starter.common.types.exception.BizException;

/**
 * 存储业务异常
 *
 * @author jinty
 * @since 1.0
 */
public class StorageException extends BizException {
    public StorageException(StorageBizCode bizCode) {
        super(bizCode);
    }

    public static void throwIf(boolean condition, StorageBizCode bizCode) {
        BizException.throwIf(condition, bizCode);
    }
}
