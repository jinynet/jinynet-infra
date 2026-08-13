package com.example.apt.model;

import java.util.Collections;
import java.util.List;

/**
 * API 服务元数据
 * <p>
 * 对应一个被 {@code @Api} 标注的类，包含类名和该类下所有 API 操作。
 *
 * @author example
 */
public class ServiceMetadata {

    private final String typeName;
    private final String simpleName;
    private final List<OperationMetadata> operations;
    private final Doc doc;

    public ServiceMetadata(
            String typeName,
            String simpleName,
            List<OperationMetadata> operations,
            Doc doc
    ) {
        this.typeName = typeName;
        this.simpleName = simpleName;
        this.operations = operations != null
                ? Collections.unmodifiableList(operations)
                : Collections.emptyList();
        this.doc = doc;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getSimpleName() {
        return simpleName;
    }

    public List<OperationMetadata> getOperations() {
        return operations;
    }

    public Doc getDoc() {
        return doc;
    }

    @Override
    public String toString() {
        return "Service{" + typeName + ", operations=" + operations.size() +
                (doc != null ? ", doc=" + doc.getValue() : "") + "}";
    }
}
