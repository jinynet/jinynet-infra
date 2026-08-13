package com.example.apt.model;

import java.util.Collections;
import java.util.List;

/**
 * API 操作元数据
 * <p>
 * 对应一个 API 方法，包含方法名、返回类型、参数列表和 Javadoc 文档。
 *
 * @author example
 */
public class OperationMetadata {

    private final String name;
    private final String returnType;
    private final List<ParameterMetadata> parameters;
    private final Doc doc;

    public OperationMetadata(
            String name,
            String returnType,
            List<ParameterMetadata> parameters,
            Doc doc
    ) {
        this.name = name;
        this.returnType = returnType;
        this.parameters = parameters != null
                ? Collections.unmodifiableList(parameters)
                : Collections.emptyList();
        this.doc = doc;
    }

    public String getName() {
        return name;
    }

    public String getReturnType() {
        return returnType;
    }

    public List<ParameterMetadata> getParameters() {
        return parameters;
    }

    public Doc getDoc() {
        return doc;
    }

    @Override
    public String toString() {
        return "Operation{" + returnType + " " + name + "(" + parameters + ")" +
                (doc != null ? ", doc=" + doc.getValue() : "") + "}";
    }
}
