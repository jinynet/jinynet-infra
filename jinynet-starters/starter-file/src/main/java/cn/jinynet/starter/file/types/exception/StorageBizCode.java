package cn.jinynet.starter.file.types.exception;

import cn.jinynet.starter.common.types.exception.BizCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文件存储错误码
 * <p>
 * 段位范围：<b>10800-10899</b>（参见 {@link cn.jinynet.starter.common.types.exception.BizCode} 段位规范）
 *
 * @author jinty
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public enum StorageBizCode implements BizCode {

    /**
     * 文件上传失败
     */
    UPLOAD_FAIL(10800, "文件上传失败"),
    /**
     * 文件下载失败
     */
    DOWNLOAD_FAIL(10801, "文件下载失败"),
    /**
     * 文件删除失败
     */
    DELETE_FAIL(10802, "文件删除失败"),
    /**
     * 文件格式不支持
     */
    FORMAT_NOT_SUPPORT(10803, "文件格式不支持"),
    /**
     * 文件大小超出允许范围
     */
    SIZE_EXCEED(10806, "文件大小超出允许范围"),
    /**
     * 文件名不能为空
     */
    NAME_EMPTY(10807, "文件名不能为空"),
    /**
     * 分片上传失败
     */
    UPLOAD_CHUNK_FAIL(10810, "分片上传失败"),
    /**
     * 分片合并失败
     */
    MERGE_CHUNK_FAIL(10811, "分片合并失败"),

    ;
    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 提示信息
     */
    private final String msg;
}
