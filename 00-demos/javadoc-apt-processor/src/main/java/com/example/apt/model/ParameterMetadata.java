package com.example.apt.model;

/**
 * API 参数元数据
 * <p>
 * 记录一个方法参数的名称、类型和 Javadoc 描述。
 *
 * @author example
 */
public class ParameterMetadata {

    private final String name;
    private final String typeName;
    private final Doc doc;

    public ParameterMetadata(String name, String typeName, Doc doc) {
        this.name = name;
        this.typeName = typeName;
        this.doc = doc;
    }

    public String getName() {
        return name;
    }

    public String getTypeName() {
        return typeName;
    }

    public Doc getDoc() {
        return doc;
    }

    @Override
    public String toString() {
        return "Parameter{" + typeName + " " + name +
                (doc != null ? ", doc=" + doc.getValue() : "") + "}";
    }
}
