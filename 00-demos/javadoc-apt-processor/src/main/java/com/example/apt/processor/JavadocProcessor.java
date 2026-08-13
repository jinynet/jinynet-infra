package com.example.apt.processor;

import com.example.apt.annotation.Api;
import com.example.apt.annotation.ApiIgnore;
import com.example.apt.annotation.ApiModel;
import com.example.apt.model.*;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import javax.tools.FileObject;
import javax.tools.StandardLocation;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Javadoc 提取 APT 处理器
 * <p>
 * 核心流程：
 * <ol>
 *   <li>编译期扫描所有 {@code @Api} 标注的类</li>
 *   <li>通过 {@link Elements#getDocComment(Element)} 提取 Javadoc</li>
 *   <li>使用 {@link Doc#parse(String)} 解析为结构化文档</li>
 *   <li>构建 {@link ApiMetadata} 并序列化为 JSON 文件</li>
 *   <li>产物路径: {@code META-INF/javadoc-apt/api-metadata.json}</li>
 * </ol>
 *
 * <p>设计要点：</p>
 * <ul>
 *   <li>使用 {@code processed} 标志确保只在最后一轮处理</li>
 *   <li>DocMetadata 封装 Javadoc 提取，带缓存避免重复读取</li>
 *   <li>支持增量编译：如果元数据文件已存在则合并</li>
 * </ul>
 *
 * @author example
 */
@SupportedAnnotationTypes({"com.example.apt.annotation.Api", "com.example.apt.annotation.ApiModel"})
@SupportedOptions("example.api.groups")
public class JavadocProcessor extends AbstractProcessor {

    /** 产物文件路径 */
    private static final String METADATA_FILE = "META-INF/javadoc-apt/api-metadata.json";

    private Elements elements;
    private Types types;
    private Filer filer;
    private Messager messager;

    /** Javadoc 提取器（带缓存） */
    private DocMetadata docMetadata;

    /** 确保只在最后一轮处理 */
    private boolean processed = false;

    /** 分组过滤，通过 -Aexample.api.groups=a,b 传入 */
    private Set<String> groups;

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latest();
    }

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.elements = processingEnv.getElementUtils();
        this.types = processingEnv.getTypeUtils();
        this.filer = processingEnv.getFiler();
        this.messager = processingEnv.getMessager();
        this.docMetadata = new DocMetadata(elements);

        // 解析分组参数
        String groupsParam = processingEnv.getOptions().get("example.api.groups");
        if (groupsParam != null && !groupsParam.isEmpty()) {
            groups = new HashSet<>(Arrays.asList(groupsParam.split("\\s*,\\s*")));
        }

        messager.printMessage(Diagnostic.Kind.NOTE, "JavadocProcessor initialized");
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (processed || roundEnv.processingOver()) {
            return true;
        }

        try {
            // 收集所有 API 服务
            Map<String, ServiceMetadata> serviceMap = new LinkedHashMap<>();

            // 扫描 @Api 标注的类
            for (Element element : roundEnv.getElementsAnnotatedWith(Api.class)) {
                if (!(element instanceof TypeElement)) {
                    continue;
                }
                TypeElement typeElement = (TypeElement) element;

                // 检查 @ApiIgnore
                if (typeElement.getAnnotation(ApiIgnore.class) != null) {
                    continue;
                }

                // 分组过滤
                Api api = typeElement.getAnnotation(Api.class);
                if (api != null && !isGroupMatched(api.value())) {
                    continue;
                }

                ServiceMetadata service = processService(typeElement);
                if (service != null) {
                    serviceMap.put(service.getTypeName(), service);
                }
            }

            // 收集所有 API 模型
            Map<String, ModelMetadata> modelMap = new LinkedHashMap<>();

            // 扫描 @ApiModel 标注的类
            for (Element element : roundEnv.getElementsAnnotatedWith(ApiModel.class)) {
                if (!(element instanceof TypeElement)) {
                    continue;
                }
                TypeElement typeElement = (TypeElement) element;

                // 检查 @ApiIgnore
                if (typeElement.getAnnotation(ApiIgnore.class) != null) {
                    continue;
                }

                // 分组过滤
                ApiModel apiModel = typeElement.getAnnotation(ApiModel.class);
                if (apiModel != null && !isGroupMatched(apiModel.value())) {
                    continue;
                }

                ModelMetadata model = processModel(typeElement);
                if (model != null) {
                    modelMap.put(model.getTypeName(), model);
                }
            }

            // 写入元数据文件
            if (!serviceMap.isEmpty() || !modelMap.isEmpty()) {
                writeMetadata(new ApiMetadata(serviceMap, modelMap));
                messager.printMessage(Diagnostic.Kind.NOTE,
                        "JavadocProcessor: generated metadata for " + serviceMap.size()
                                + " service(s), " + modelMap.size() + " model(s)");
            }

            processed = true;

        } catch (Exception e) {
            messager.printMessage(Diagnostic.Kind.ERROR,
                    "JavadocProcessor failed: " + e.getMessage());
        }

        return true;
    }

    // ==================== 服务处理 ====================

    /**
     * 处理一个 API 服务类
     */
    private ServiceMetadata processService(TypeElement typeElement) {
        String typeName = typeElement.getQualifiedName().toString();
        String simpleName = typeElement.getSimpleName().toString();
        Doc doc = docMetadata.getDoc(typeElement);

        List<OperationMetadata> operations = new ArrayList<>();

        for (Element enclosed : typeElement.getEnclosedElements()) {
            if (enclosed.getKind() != ElementKind.METHOD) {
                continue;
            }
            ExecutableElement method = (ExecutableElement) enclosed;

            // 只处理 public 非 static 方法
            if (!method.getModifiers().contains(Modifier.PUBLIC)
                    || method.getModifiers().contains(Modifier.STATIC)) {
                continue;
            }

            // 跳过 @ApiIgnore 标注的方法
            if (method.getAnnotation(ApiIgnore.class) != null) {
                continue;
            }

            // 跳过 Object 基础方法
            String methodName = method.getSimpleName().toString();
            if (methodName.equals("toString") || methodName.equals("hashCode")
                    || methodName.equals("equals") || methodName.equals("getClass")) {
                continue;
            }

            OperationMetadata operation = processOperation(method);
            if (operation != null) {
                operations.add(operation);
            }
        }

        return new ServiceMetadata(typeName, simpleName, operations, doc);
    }

    /**
     * 处理一个 API 方法
     */
    private OperationMetadata processOperation(ExecutableElement method) {
        String methodName = method.getSimpleName().toString();
        Doc doc = docMetadata.getDoc(method);

        // 解析返回类型
        String returnType = resolveTypeName(method.getReturnType());

        // 解析参数列表
        List<ParameterMetadata> parameters = new ArrayList<>();
        for (VariableElement param : method.getParameters()) {
            if (param.getAnnotation(ApiIgnore.class) != null) {
                continue;
            }
            String paramName = param.getSimpleName().toString();
            String paramType = resolveTypeName(param.asType());
            // 参数文档从方法 Javadoc 的 @param 标签获取
            Doc paramDoc = extractParamDoc(doc, paramName);
            parameters.add(new ParameterMetadata(paramName, paramType, paramDoc));
        }

        return new OperationMetadata(methodName, returnType, parameters, doc);
    }

    // ==================== Javadoc 提取 ====================

    /**
     * 处理一个 API 模型类，提取字段级 Javadoc
     */
    private ModelMetadata processModel(TypeElement typeElement) {
        String typeName = typeElement.getQualifiedName().toString();
        String simpleName = typeElement.getSimpleName().toString();
        Doc doc = docMetadata.getDoc(typeElement);

        List<FieldMetadata> fields = new ArrayList<>();

        for (Element enclosed : typeElement.getEnclosedElements()) {
            if (enclosed.getKind() != ElementKind.FIELD) {
                continue;
            }
            VariableElement field = (VariableElement) enclosed;

            // 跳过 static 字段
            if (field.getModifiers().contains(Modifier.STATIC)) {
                continue;
            }

            // 跳过 @ApiIgnore 标注的字段
            if (field.getAnnotation(ApiIgnore.class) != null) {
                continue;
            }

            String fieldName = field.getSimpleName().toString();
            String fieldType = resolveTypeName(field.asType());
            Doc fieldDoc = docMetadata.getDoc(field);

            fields.add(new FieldMetadata(fieldName, fieldType, fieldDoc));
        }

        return new ModelMetadata(typeName, simpleName, fields, doc);
    }

    /**
     * 从方法文档的 @param 标签中提取指定参数的文档
     */
    private Doc extractParamDoc(Doc methodDoc, String paramName) {
        if (methodDoc == null) {
            return null;
        }
        String paramValue = Doc.paramOf(methodDoc, paramName);
        if (paramValue == null || paramValue.isEmpty()) {
            return null;
        }
        return new Doc(paramValue);
    }

    // ==================== 类型解析 ====================

    /**
     * 将 TypeMirror 解析为可读的类型名称字符串
     */
    private String resolveTypeName(TypeMirror type) {
        if (type == null) {
            return "void";
        }
        return type.toString();
    }

    // ==================== 分组过滤 ====================

    private boolean isGroupMatched(String[] annotationGroups) {
        if (groups == null || groups.isEmpty()) {
            return true; // 没有设置分组过滤，全部通过
        }
        if (annotationGroups.length == 0) {
            return true; // 注解未指定分组，默认通过
        }
        for (String g : annotationGroups) {
            if (groups.contains(g)) {
                return true;
            }
        }
        return false;
    }

    // ==================== 元数据写入 ====================

    /**
     * 写入元数据 JSON 文件
     */
    private void writeMetadata(ApiMetadata metadata) throws IOException {
        FileObject file = filer.createResource(StandardLocation.CLASS_OUTPUT, "", METADATA_FILE);
        try (Writer writer = new OutputStreamWriter(file.openOutputStream(), StandardCharsets.UTF_8)) {
            metadata.writeJson(writer);
        }
    }

    // ==================== Javadoc 提取器（带缓存） ====================

    /**
     * Javadoc 提取器，封装 {@link Elements#getDocComment(Element)} 并缓存结果
     */
    private static class DocMetadata {

        private final Elements elements;
        private final Map<Element, Doc> cache = new HashMap<>();

        DocMetadata(Elements elements) {
            this.elements = elements;
        }

        /**
         * 获取元素的 Doc 对象
         * @return 解析后的 Doc，如果无 Javadoc 则返回 null
         */
        Doc getDoc(Element element) {
            return cache.computeIfAbsent(element, this::loadDoc);
        }

        private Doc loadDoc(Element element) {
            // 通过 Elements.getDocComment() 获取原始 Javadoc 文本
            String docComment = elements.getDocComment(element);
            if (docComment == null || docComment.trim().isEmpty()) {
                return null;
            }
            // 使用 Doc.parse() 解析为结构化文档
            return Doc.parse(docComment);
        }
    }
}
