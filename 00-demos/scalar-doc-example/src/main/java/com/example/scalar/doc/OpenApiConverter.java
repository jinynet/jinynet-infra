package com.example.scalar.doc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * APT 元数据 → OpenAPI 3.0 转换器
 * <p>
 * 在应用启动时从 classpath 读取 APT 处理器生成的 {@code api-metadata.json}，
 * 将自定义元数据格式转换为标准 OpenAPI 3.0 JSON，供 Scalar UI 渲染。
 *
 * <p>转换规则：
 * <ul>
 *   <li>类名 UserApi → base path /users（去后缀 + 小写 + 复数化）</li>
 *   <li>方法名推断 HTTP 方法：create,add → POST; update,modify → PUT; delete,remove → DELETE; 其他 → GET</li>
 *   <li>名为 id 的参数 → path parameter</li>
 *   <li>POST/PUT 的复杂类型参数 → request body</li>
 *   <li>其他参数 → query parameter</li>
 *   <li>Java 类型映射到 OpenAPI schema：int→integer/int32, String→string, 自定义对象→$ref</li>
 *   <li>自定义对象 schema 通过反射自动生成</li>
 *   <li>@throws 异常映射到 HTTP 状态码：IllegalArgumentException→400, NoSuchElementException→404</li>
 * </ul>
 *
 * @author example
 */
@Component
public class OpenApiConverter {

    private static final String METADATA_PATH = "/META-INF/javadoc-apt/api-metadata.json";

    private String openApiJson;

    /** OpenAPI 结构化数据（供 DOCX 等其他格式使用） */
    private Map<String, Object> openApiMap;

    /** APT 生成的模型元数据 (运行时从 JSON 读取) */
    private JsonNode modelsNode;

    /** 已注册的 schema（运行时缓存） */
    private final Map<String, Map<String, Object>> schemas = new LinkedHashMap<>();

    @PostConstruct
    public void init() throws IOException {
        try (InputStream is = getClass().getResourceAsStream(METADATA_PATH)) {
            if (is == null) {
                throw new IllegalStateException(
                        "api-metadata.json not found on classpath. "
                                + "Ensure the project is compiled with the Javadoc APT processor "
                                + "and -Aexample.api.groups=default is set.");
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new InputStreamReader(is, StandardCharsets.UTF_8));
            this.modelsNode = root.get("models");
            this.openApiJson = convert(root);
        }
    }

    public String getOpenApiJson() {
        return openApiJson;
    }

    /**
     * 返回 OpenAPI 结构化数据，供 DOCX 生成器等其他组件使用
     */
    public Map<String, Object> getOpenApiMap() {
        return openApiMap;
    }

    // ==================== 核心转换逻辑 ====================

    @SuppressWarnings("unchecked")
    private String convert(JsonNode metadata) throws IOException {
        Map<String, Object> openapi = new LinkedHashMap<>();
        openapi.put("openapi", "3.0.3");

        // Info
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("title", "API Documentation");
        info.put("version", "1.0.0");
        info.put("description", "由 Javadoc APT 处理器从 Javadoc 注释自动生成，Scalar UI 渲染展示");
        openapi.put("info", info);

        // Servers
        List<Map<String, Object>> servers = new ArrayList<>();
        servers.add(Map.of("url", "/", "description", "本地开发服务器"));
        openapi.put("servers", servers);

        // Tags & Paths
        List<Map<String, Object>> tags = new ArrayList<>();
        Map<String, Object> paths = new LinkedHashMap<>();

        JsonNode servicesNode = metadata.get("services");
        if (servicesNode != null) {
            Iterator<Map.Entry<String, JsonNode>> it = servicesNode.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> entry = it.next();
                processService(entry.getValue(), tags, paths);
            }
        }

        openapi.put("tags", tags);
        openapi.put("paths", paths);

        // Components / Schemas
        Map<String, Object> components = new LinkedHashMap<>();
        components.put("schemas", schemas);
        openapi.put("components", components);

        // 保存结构化数据供 DOCX 等其他格式使用
        this.openApiMap = openapi;

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper.writeValueAsString(openapi);
    }

    private void processService(JsonNode serviceNode,
                                 List<Map<String, Object>> tags,
                                 Map<String, Object> paths) {
        String simpleName = serviceNode.get("simpleName").asText();
        String basePath = inferBasePath(simpleName);

        // Tag
        Map<String, Object> tag = new LinkedHashMap<>();
        tag.put("name", simpleName);
        JsonNode docNode = serviceNode.get("doc");
        if (docNode != null && docNode.has("value") && !docNode.get("value").isNull()) {
            tag.put("description", docNode.get("value").asText());
        }
        tags.add(tag);

        // Operations
        JsonNode operationsNode = serviceNode.get("operations");
        if (operationsNode != null) {
            for (JsonNode opNode : operationsNode) {
                processOperation(opNode, simpleName, basePath, paths);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void processOperation(JsonNode opNode,
                                   String tagName,
                                   String basePath,
                                   Map<String, Object> paths) {
        String methodName = opNode.get("name").asText();
        String httpMethod = inferHttpMethod(methodName);
        String path = inferPath(basePath, opNode);

        Map<String, Object> operation = new LinkedHashMap<>();
        operation.put("tags", List.of(tagName));
        operation.put("operationId", methodName);

        // Summary + Description
        JsonNode docNode = opNode.get("doc");
        if (docNode != null && docNode.has("value") && !docNode.get("value").isNull()) {
            String docValue = docNode.get("value").asText();
            operation.put("summary", extractSummary(docValue));
            operation.put("description", docValue);
        }

        // Parameters & Request Body
        List<Map<String, Object>> parameters = new ArrayList<>();
        JsonNode paramsNode = opNode.get("parameters");
        if (paramsNode != null) {
            for (JsonNode paramNode : paramsNode) {
                String paramName = paramNode.get("name").asText();
                String paramType = paramNode.get("typeName").asText();
                String location = inferParamLocation(paramName, paramType, httpMethod, path);

                JsonNode paramDocNode = paramNode.get("doc");
                String paramDesc = null;
                if (paramDocNode != null && paramDocNode.has("value") && !paramDocNode.get("value").isNull()) {
                    paramDesc = paramDocNode.get("value").asText();
                }

                if ("body".equals(location)) {
                    // Request body
                    Map<String, Object> requestBody = new LinkedHashMap<>();
                    requestBody.put("required", true);
                    requestBody.put("description", paramDesc != null ? paramDesc : "请求体");
                    Map<String, Object> content = new LinkedHashMap<>();
                    Map<String, Object> mediaType = new LinkedHashMap<>();
                    mediaType.put("schema", mapTypeToSchema(paramType));
                    content.put("application/json", mediaType);
                    requestBody.put("content", content);
                    operation.put("requestBody", requestBody);
                } else {
                    // Path or query parameter
                    Map<String, Object> param = new LinkedHashMap<>();
                    param.put("name", paramName);
                    param.put("in", location);
                    param.put("required", "path".equals(location));
                    param.put("schema", mapTypeToSchema(paramType));
                    if (paramDesc != null) {
                        param.put("description", paramDesc);
                    }
                    parameters.add(param);
                }
            }
        }
        if (!parameters.isEmpty()) {
            operation.put("parameters", parameters);
        }

        // Responses
        String returnType = opNode.get("returnType").asText();
        buildResponses(operation, returnType, docNode);

        // Add to paths
        Map<String, Object> pathItem = (Map<String, Object>) paths.computeIfAbsent(
                path, k -> new LinkedHashMap<>());
        pathItem.put(httpMethod, operation);
    }

    // ==================== Responses 构建 ====================

    private void buildResponses(Map<String, Object> operation,
                                 String returnType,
                                 JsonNode docNode) {
        Map<String, Object> responses = new LinkedHashMap<>();

        // 200 OK
        Map<String, Object> okResponse = new LinkedHashMap<>();
        String returnDesc = null;
        if (docNode != null && docNode.has("returnValue") && !docNode.get("returnValue").isNull()) {
            returnDesc = docNode.get("returnValue").asText();
        }
        okResponse.put("description", returnDesc != null ? returnDesc : "成功响应");

        if (returnType != null && !"void".equals(returnType)) {
            Map<String, Object> responseSchema = mapTypeToSchema(returnType);
            if (responseSchema != null) {
                Map<String, Object> content = new LinkedHashMap<>();
                Map<String, Object> mediaType = new LinkedHashMap<>();
                mediaType.put("schema", responseSchema);
                content.put("application/json", mediaType);
                okResponse.put("content", content);
            }
        }
        responses.put("200", okResponse);

        // @throws → error responses
        if (docNode != null && docNode.has("throwsValueMap") && !docNode.get("throwsValueMap").isNull()) {
            JsonNode throwsNode = docNode.get("throwsValueMap");
            Iterator<Map.Entry<String, JsonNode>> it = throwsNode.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> entry = it.next();
                String statusCode = inferStatusCode(entry.getKey());
                if (!responses.containsKey(statusCode)) {
                    Map<String, Object> errResponse = new LinkedHashMap<>();
                    errResponse.put("description", entry.getValue().asText());
                    responses.put(statusCode, errResponse);
                }
            }
        }

        operation.put("responses", responses);
    }

    // ==================== 推断逻辑 ====================

    /**
     * 从类名推断 REST base path
     * <p>
     * UserApi → /users, OrderController → /orders
     */
    private String inferBasePath(String className) {
        String name = className;
        if (name.endsWith("Controller")) {
            name = name.substring(0, name.length() - "Controller".length());
        }
        if (name.endsWith("Api")) {
            name = name.substring(0, name.length() - "Api".length());
        }
        if (!name.isEmpty()) {
            name = Character.toLowerCase(name.charAt(0)) + name.substring(1);
        }
        if (!name.isEmpty() && !name.endsWith("s")) {
            name = name + "s";
        }
        return "/" + name;
    }

    /**
     * 从方法名推断 HTTP 方法
     */
    private String inferHttpMethod(String methodName) {
        if (methodName.startsWith("create") || methodName.startsWith("add")) {
            return "post";
        }
        if (methodName.startsWith("update") || methodName.startsWith("modify")) {
            return "put";
        }
        if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            return "delete";
        }
        return "get";
    }

    /**
     * 从 base path 和方法参数推断完整 path
     */
    private String inferPath(String basePath, JsonNode opNode) {
        String methodName = opNode.get("name").asText();

        boolean hasIdParam = false;
        JsonNode paramsNode = opNode.get("parameters");
        if (paramsNode != null) {
            for (JsonNode p : paramsNode) {
                if ("id".equals(p.get("name").asText())) {
                    hasIdParam = true;
                    break;
                }
            }
        }

        if (hasIdParam) {
            return basePath + "/{id}";
        }
        return basePath;
    }

    /**
     * 推断参数位置：path / query / body
     */
    private String inferParamLocation(String paramName, String paramType,
                                      String httpMethod, String path) {
        if (path.contains("{" + paramName + "}")) {
            return "path";
        }
        if (("post".equals(httpMethod) || "put".equals(httpMethod)) && isCustomType(paramType)) {
            return "body";
        }
        return "query";
    }

    /**
     * 异常类型 → HTTP 状态码
     */
    private String inferStatusCode(String exceptionType) {
        String simple = exceptionType;
        int dot = exceptionType.lastIndexOf('.');
        if (dot >= 0) {
            simple = exceptionType.substring(dot + 1);
        }
        return switch (simple) {
            case "IllegalArgumentException", "NullPointerException",
                 "MethodArgumentNotValidException" -> "400";
            case "NoSuchElementException" -> "404";
            case "IllegalStateException" -> "409";
            case "UnsupportedOperationException" -> "405";
            default -> "500";
        };
    }

    // ==================== 类型映射 ====================

    /**
     * Java 类型名 → OpenAPI schema
     */
    private Map<String, Object> mapTypeToSchema(String typeName) {
        if (typeName == null || typeName.equals("void") || typeName.equals("java.lang.Void")) {
            return null;
        }

        // ResponseEntity<T> → 解包为 T
        if (typeName.startsWith("org.springframework.http.ResponseEntity<")) {
            String innerType = extractGenericParam(typeName);
            return mapTypeToSchema(innerType);
        }

        // List<T> → array
        if (typeName.startsWith("java.util.List<")
                || typeName.startsWith("java.util.Collection<")
                || typeName.startsWith("java.util.Set<")) {
            String elementType = extractGenericParam(typeName);
            Map<String, Object> schema = new LinkedHashMap<>();
            schema.put("type", "array");
            schema.put("items", mapTypeToSchema(elementType));
            return schema;
        }

        return switch (typeName) {
            case "int", "java.lang.Integer" -> schema("integer", "int32");
            case "long", "java.lang.Long" -> schema("integer", "int64");
            case "float", "java.lang.Float" -> schema("number", "float");
            case "double", "java.lang.Double" -> schema("number", "double");
            case "boolean", "java.lang.Boolean" -> schema("boolean", null);
            case "java.lang.String", "java.lang.CharSequence" -> schema("string", null);
            case "java.math.BigDecimal" -> schema("number", null);
            case "java.math.BigInteger" -> schema("integer", null);
            case "java.time.LocalDateTime", "java.time.ZonedDateTime",
                 "java.time.OffsetDateTime", "java.util.Date" -> schema("string", "date-time");
            case "java.time.LocalDate" -> schema("string", "date");
            case "java.time.LocalTime" -> schema("string", "time");
            case "java.util.UUID" -> schema("string", "uuid");
            default -> {
                String simpleName = simpleClassName(typeName);
                registerSchema(typeName);
                yield Map.of("$ref", "#/components/schemas/" + simpleName);
            }
        };
    }

    private Map<String, Object> schema(String type, String format) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("type", type);
        if (format != null) {
            s.put("format", format);
        }
        return s;
    }

    /**
     * 判断是否为自定义复杂类型（非基本类型、非包装类、非字符串、非集合）
     */
    private boolean isCustomType(String typeName) {
        return switch (typeName) {
            case "int", "java.lang.Integer", "long", "java.lang.Long",
                 "float", "java.lang.Float", "double", "java.lang.Double",
                 "boolean", "java.lang.Boolean", "java.lang.String", "java.lang.CharSequence",
                 "java.math.BigDecimal", "java.math.BigInteger",
                 "void", "java.lang.Object" -> false;
            default -> !typeName.startsWith("java.util.");
        };
    }

    // ==================== Schema 生成 ====================

    /**
     * 为自定义类型生成 OpenAPI schema
     * <p>
     * 优先使用 APT 提取的模型元数据（含字段级 Javadoc），
     * 如果元数据中不存在该类型，回退到反射（仅类型信息，无描述）。
     */
    private void registerSchema(String typeName) {
        String simpleName = simpleClassName(typeName);
        if (schemas.containsKey(simpleName)) {
            return;
        }

        // 占位，防止递归
        schemas.put(simpleName, Map.of("type", "object"));

        // 优先：APT 模型元数据
        if (modelsNode != null && modelsNode.has(typeName)) {
            registerSchemaFromMetadata(typeName, modelsNode.get(typeName));
            return;
        }

        // 回退：反射
        registerSchemaFromReflection(typeName);
    }

    /**
     * 从 APT 元数据生成 schema（含字段级 Javadoc 描述）
     */
    private void registerSchemaFromMetadata(String typeName, JsonNode modelNode) {
        String simpleName = simpleClassName(typeName);
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");

        // 类级 Javadoc → schema description
        JsonNode docNode = modelNode.get("doc");
        if (docNode != null && docNode.has("value") && !docNode.get("value").isNull()) {
            schema.put("description", docNode.get("value").asText());
        }

        Map<String, Object> properties = new LinkedHashMap<>();

        JsonNode fieldsNode = modelNode.get("fields");
        if (fieldsNode != null) {
            for (JsonNode fieldNode : fieldsNode) {
                String fieldName = fieldNode.get("name").asText();
                String fieldType = fieldNode.get("typeName").asText();

                Map<String, Object> fieldSchema = mapTypeToSchema(fieldType);
                if (fieldSchema != null) {
                    // 字段 Javadoc → property description
                    JsonNode fieldDocNode = fieldNode.get("doc");
                    if (fieldDocNode != null && fieldDocNode.has("value")
                            && !fieldDocNode.get("value").isNull()) {
                        fieldSchema = new LinkedHashMap<>(fieldSchema);
                        fieldSchema.put("description", fieldDocNode.get("value").asText());
                    }
                    properties.put(fieldName, fieldSchema);
                }
            }
        }

        schema.put("properties", properties);
        schemas.put(simpleName, schema);
    }

    /**
     * 通过反射生成 schema（无字段描述，仅类型信息）
     */
    private void registerSchemaFromReflection(String typeName) {
        String simpleName = simpleClassName(typeName);
        try {
            Class<?> clazz = Class.forName(typeName);
            Map<String, Object> schema = new LinkedHashMap<>();
            schema.put("type", "object");

            Map<String, Object> properties = new LinkedHashMap<>();

            for (Field field : clazz.getDeclaredFields()) {
                int mods = field.getModifiers();
                if (Modifier.isStatic(mods) || Modifier.isTransient(mods)) {
                    continue;
                }

                String fieldName = field.getName();

                // 处理泛型字段 (如 List<User>)
                if (field.getGenericType() instanceof ParameterizedType pt) {
                    java.lang.reflect.Type[] typeArgs = pt.getActualTypeArguments();
                    if (java.util.Collection.class.isAssignableFrom(field.getType())
                            && typeArgs.length > 0) {
                        String elementType = typeArgs[0].getTypeName();
                        Map<String, Object> arrSchema = new LinkedHashMap<>();
                        arrSchema.put("type", "array");
                        arrSchema.put("items", mapTypeToSchema(elementType));
                        properties.put(fieldName, arrSchema);
                        continue;
                    }
                }

                properties.put(fieldName, mapTypeToSchema(field.getType().getName()));
            }

            schema.put("properties", properties);
            schemas.put(simpleName, schema);
        } catch (ClassNotFoundException e) {
            // 保留占位的 object schema
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 提取 Javadoc 第一行作为 summary
     */
    private String extractSummary(String docValue) {
        if (docValue == null) {
            return null;
        }
        int idx = docValue.indexOf('\n');
        String firstLine = idx > 0 ? docValue.substring(0, idx).trim() : docValue.trim();
        // 清理 HTML 标签
        return firstLine.replaceAll("<[^>]+>", "").trim();
    }

    /**
     * 提取泛型参数类型名
     */
    private String extractGenericParam(String typeName) {
        int start = typeName.indexOf('<');
        int end = typeName.lastIndexOf('>');
        if (start >= 0 && end > start) {
            return typeName.substring(start + 1, end).trim();
        }
        return "java.lang.Object";
    }

    /**
     * 获取类的简单名称
     */
    private String simpleClassName(String typeName) {
        int idx = typeName.lastIndexOf('.');
        return idx >= 0 ? typeName.substring(idx + 1) : typeName;
    }
}
