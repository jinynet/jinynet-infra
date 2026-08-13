package com.example.apt.model;

import java.util.Collections;
import java.util.List;

/**
 * API 模型元数据
 * <p>
 * 对应一个被 {@code @ApiModel} 标注的类，包含类名、字段列表和 Javadoc 文档。
 * 用于生成 OpenAPI Schema 的字段描述。
 *
 * @author example
 */
public class ModelMetadata {

    private final String typeName;
    private final String simpleName;
    private final List<FieldMetadata> fields;
    private final Doc doc;

    public ModelMetadata(
            String typeName,
            String simpleName,
            List<FieldMetadata> fields,
            Doc doc
    ) {
        this.typeName = typeName;
        this.simpleName = simpleName;
        this.fields = fields != null
                ? Collections.unmodifiableList(fields)
                : Collections.emptyList();
        this.doc = doc;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getSimpleName() {
        return simpleName;
    }

    public List<FieldMetadata> getFields() {
        return fields;
    }

    public Doc getDoc() {
        return doc;
    }

    @Override
    public String toString() {
        return "Model{" + typeName + ", fields=" + fields.size() +
                (doc != null ? ", doc=" + doc.getValue() : "") + "}";
    }
}
