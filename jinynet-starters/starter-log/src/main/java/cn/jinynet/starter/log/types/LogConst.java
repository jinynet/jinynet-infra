package cn.jinynet.starter.log.types;

public interface LogConst {
    /**
     * 链路追踪ID的MDC存储键名，用于日志上下文绑定
     */
    String MDC_TRACE_ID = "traceId";

    /**
     * 操作日志-操作类型：新增
     */
    String OPERATE_TYPE_ADD = "新增";

    /**
     * 操作日志-操作类型：修改
     */
    String OPERATE_TYPE_UPDATE = "修改";

    /**
     * 操作日志-操作类型：删除
     */
    String OPERATE_TYPE_DELETE = "删除";

    /**
     * 操作日志-操作类型：查询
     */
    String OPERATE_TYPE_QUERY = "查询";

    /**
     * 操作日志-操作类型：导出
     */
    String OPERATE_TYPE_EXPORT = "导出";

    /**
     * 操作日志-操作类型：导入
     */
    String OPERATE_TYPE_IMPORT = "导入";
}
