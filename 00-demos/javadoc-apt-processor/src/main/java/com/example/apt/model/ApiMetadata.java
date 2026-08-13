package com.example.apt.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API 元数据根对象
 * <p>
 * 聚合所有 API 服务和模型的元数据，提供 JSON 序列化能力。
 * 这是编译期产物 {@code META-INF/javadoc-apt/api-metadata.json} 的数据结构。
 *
 * @author example
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiMetadata {

    private final Map<String, ServiceMetadata> services;
    private final Map<String, ModelMetadata> models;

    public ApiMetadata() {
        this.services = Collections.emptyMap();
        this.models = Collections.emptyMap();
    }

    public ApiMetadata(Map<String, ServiceMetadata> services) {
        this(services, null);
    }

    public ApiMetadata(Map<String, ServiceMetadata> services, Map<String, ModelMetadata> models) {
        this.services = services != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(services))
                : Collections.emptyMap();
        this.models = models != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(models))
                : Collections.emptyMap();
    }

    public Map<String, ServiceMetadata> getServices() {
        return services;
    }

    public List<ServiceMetadata> getServiceList() {
        return List.copyOf(services.values());
    }

    public Map<String, ModelMetadata> getModels() {
        return models;
    }

    public List<ModelMetadata> getModelList() {
        return List.copyOf(models.values());
    }

    /** 序列化为 JSON 写入 Writer */
    public void writeJson(Writer writer) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.writeValue(writer, this);
    }

    /** 从 JSON 反序列化（运行时使用） */
    public static ApiMetadata readJson(Reader reader) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(reader, ApiMetadata.class);
    }

    @Override
    public String toString() {
        return "ApiMetadata{services=" + services.keySet()
                + ", models=" + models.keySet() + "}";
    }
}
