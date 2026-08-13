package com.example.scalar.doc;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.*;

/**
 * 从 OpenAPI 结构生成 DOCX 接口文档
 * <p>
 * 读取 {@link OpenApiConverter} 生成的 OpenAPI 3.0 结构化数据，
 * 使用 Apache POI 生成专业的 Word 文档，包含：
 * <ul>
 *   <li>封面标题与版本信息</li>
 *   <li>按服务分组的接口列表（HTTP 方法 + 路径 + 参数表 + 响应表）</li>
 *   <li>数据模型定义（字段名 + 类型 + 描述）</li>
 * </ul>
 *
 * <p>访问 {@code /doc/download/docx} 即可下载生成的文档。
 *
 * @author example
 */
@Component
public class DocxGenerator {

    private final OpenApiConverter openApiConverter;

    public DocxGenerator(OpenApiConverter openApiConverter) {
        this.openApiConverter = openApiConverter;
    }

    /**
     * 生成 DOCX 文档字节流
     */
    public byte[] generate() throws IOException {
        Map<String, Object> openApi = openApiConverter.getOpenApiMap();
        if (openApi == null) {
            throw new IllegalStateException("OpenAPI data not initialized");
        }

        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            buildCoverPage(doc, openApi);
            buildApiSections(doc, openApi);
            buildModelSections(doc, openApi);

            doc.write(out);
            return out.toByteArray();
        }
    }

    // ==================== 封面 ====================

    @SuppressWarnings("unchecked")
    private void buildCoverPage(XWPFDocument doc, Map<String, Object> openApi) {
        Map<String, Object> info = (Map<String, Object>) openApi.get("info");
        String title = info != null ? (String) info.get("title") : "API Documentation";
        String version = info != null ? (String) info.get("version") : "1.0.0";
        String description = info != null ? (String) info.get("description") : "";

        // 空行撑开封面
        for (int i = 0; i < 6; i++) {
            doc.createParagraph();
        }

        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        addRun(p, title, 28, true, "2E5C8A");

        p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        addRun(p, "Version " + version, 12, false, "666666");

        if (description != null && !description.isEmpty()) {
            p = doc.createParagraph();
            p.setAlignment(ParagraphAlignment.CENTER);
            addRun(p, description, 10, false, "999999");
        }

        // 分页
        p = doc.createParagraph();
        p.setPageBreak(true);
    }

    // ==================== API 接口 ====================

    @SuppressWarnings("unchecked")
    private void buildApiSections(XWPFDocument doc, Map<String, Object> openApi) {
        addHeading(doc, "API 接口", 14, true, "2E5C8A");
        doc.createParagraph();

        List<Map<String, Object>> tags = (List<Map<String, Object>>) openApi.get("tags");
        Map<String, Object> paths = (Map<String, Object>) openApi.get("paths");
        if (paths == null || paths.isEmpty()) {
            return;
        }

        // 将 paths 扁平化为操作列表，按 tag 分组
        Map<String, List<OperationInfo>> grouped = new LinkedHashMap<>();
        for (Map.Entry<String, Object> pathEntry : paths.entrySet()) {
            String path = pathEntry.getKey();
            Map<String, Object> methods = (Map<String, Object>) pathEntry.getValue();
            for (Map.Entry<String, Object> methodEntry : methods.entrySet()) {
                String method = methodEntry.getKey();
                Map<String, Object> op = (Map<String, Object>) methodEntry.getValue();
                List<String> opTags = (List<String>) op.get("tags");
                String tag = (opTags != null && !opTags.isEmpty()) ? opTags.get(0) : "Default";
                grouped.computeIfAbsent(tag, k -> new ArrayList<>())
                        .add(new OperationInfo(path, method, op));
            }
        }

        // 按 tag 顺序渲染
        if (tags != null) {
            for (Map<String, Object> tag : tags) {
                String tagName = (String) tag.get("name");
                String tagDesc = (String) tag.get("description");
                List<OperationInfo> ops = grouped.remove(tagName);
                if (ops != null) {
                    buildServiceSection(doc, tagName, tagDesc, ops);
                }
            }
        }

        // 剩余未在 tags 中声明的
        for (Map.Entry<String, List<OperationInfo>> entry : grouped.entrySet()) {
            buildServiceSection(doc, entry.getKey(), null, entry.getValue());
        }
    }

    private void buildServiceSection(XWPFDocument doc, String tagName,
                                      String tagDesc, List<OperationInfo> ops) {
        addHeading(doc, tagName, 16, true, "1A1A1A");

        if (tagDesc != null && !tagDesc.isEmpty()) {
            // 清理 HTML 标签，保留纯文本
            String cleanDesc = tagDesc.replaceAll("<[^>]+>", "").trim();
            XWPFParagraph p = doc.createParagraph();
            addRun(p, cleanDesc, 10, false, "666666");
        }

        doc.createParagraph();

        for (OperationInfo op : ops) {
            buildOperation(doc, op);
        }
    }

    @SuppressWarnings("unchecked")
    private void buildOperation(XWPFDocument doc, OperationInfo op) {
        // 标题行: HTTP METHOD /path
        XWPFParagraph p = doc.createParagraph();
        p.setStyle("Heading2");
        addRun(p, op.method.toUpperCase() + "  " + op.path, 12, true, methodColor(op.method));

        // Summary
        String summary = (String) op.operation.get("summary");
        if (summary != null && !summary.isEmpty()) {
            p = doc.createParagraph();
            addRun(p, summary, 11, true, "333333");
        }

        // Description
        String desc = (String) op.operation.get("description");
        if (desc != null && !desc.isEmpty()) {
            String cleanDesc = desc.replaceAll("<[^>]+>", "").trim();
            p = doc.createParagraph();
            addRun(p, cleanDesc, 10, false, "555555");
        }

        // Parameters table
        List<Map<String, Object>> parameters = (List<Map<String, Object>>) op.operation.get("parameters");
        if (parameters != null && !parameters.isEmpty()) {
            addSubHeading(doc, "Parameters");
            XWPFTable table = doc.createTable(parameters.size() + 1, 5);
            setTableWidth(table);
            setHeaderRow(table, "Name", "Location", "Type", "Required", "Description");
            for (int i = 0; i < parameters.size(); i++) {
                Map<String, Object> param = parameters.get(i);
                XWPFTableRow row = table.getRow(i + 1);
                setCell(row, 0, (String) param.get("name"));
                setCell(row, 1, (String) param.get("in"));
                setCell(row, 2, schemaTypeStr((Map<String, Object>) param.get("schema")));
                setCell(row, 3, Boolean.TRUE.equals(param.get("required")) ? "Yes" : "No");
                setCell(row, 4, (String) param.get("description"));
            }
            doc.createParagraph();
        }

        // Request Body
        Map<String, Object> requestBody = (Map<String, Object>) op.operation.get("requestBody");
        if (requestBody != null) {
            addSubHeading(doc, "Request Body");
            p = doc.createParagraph();
            String bodyDesc = (String) requestBody.get("description");
            if (bodyDesc != null && !bodyDesc.isEmpty()) {
                addRun(p, "Description: " + bodyDesc, 10, false, "555555");
            }
            Map<String, Object> content = (Map<String, Object>) requestBody.get("content");
            if (content != null) {
                Map<String, Object> jsonMediaType = (Map<String, Object>) content.get("application/json");
                if (jsonMediaType != null) {
                    Map<String, Object> schema = (Map<String, Object>) jsonMediaType.get("schema");
                    String typeStr = schemaTypeStr(schema);
                    p = doc.createParagraph();
                    addRun(p, "Type: " + typeStr, 10, false, "555555");
                }
            }
            doc.createParagraph();
        }

        // Responses table
        Map<String, Object> responses = (Map<String, Object>) op.operation.get("responses");
        if (responses != null && !responses.isEmpty()) {
            addSubHeading(doc, "Responses");
            List<Map.Entry<String, Object>> sorted = new ArrayList<>(responses.entrySet());
            sorted.sort(Comparator.comparing(e -> e.getKey()));
            XWPFTable table = doc.createTable(sorted.size() + 1, 2);
            setTableWidth(table);
            setHeaderRow(table, "Status", "Description");
            for (int i = 0; i < sorted.size(); i++) {
                Map.Entry<String, Object> entry = sorted.get(i);
                XWPFTableRow row = table.getRow(i + 1);
                setCell(row, 0, entry.getKey());
                Map<String, Object> resp = (Map<String, Object>) entry.getValue();
                setCell(row, 1, (String) resp.get("description"));
            }
            doc.createParagraph();
        }

        doc.createParagraph();
    }

    // ==================== 数据模型 ====================

    @SuppressWarnings("unchecked")
    private void buildModelSections(XWPFDocument doc, Map<String, Object> openApi) {
        Map<String, Object> components = (Map<String, Object>) openApi.get("components");
        if (components == null) {
            return;
        }
        Map<String, Object> schemas = (Map<String, Object>) components.get("schemas");
        if (schemas == null || schemas.isEmpty()) {
            return;
        }

        addHeading(doc, "Data Models", 14, true, "2E5C8A");
        doc.createParagraph();

        for (Map.Entry<String, Object> entry : schemas.entrySet()) {
            String name = entry.getKey();
            Map<String, Object> schema = (Map<String, Object>) entry.getValue();
            buildModelSection(doc, name, schema);
        }
    }

    @SuppressWarnings("unchecked")
    private void buildModelSection(XWPFDocument doc, String name, Map<String, Object> schema) {
        addHeading(doc, name, 16, true, "1A1A1A");

        String desc = (String) schema.get("description");
        if (desc != null && !desc.isEmpty()) {
            String cleanDesc = desc.replaceAll("<[^>]+>", "").trim();
            XWPFParagraph p = doc.createParagraph();
            addRun(p, cleanDesc, 10, false, "666666");
        }
        doc.createParagraph();

        Map<String, Object> properties = (Map<String, Object>) schema.get("properties");
        if (properties == null || properties.isEmpty()) {
            return;
        }

        XWPFTable table = doc.createTable(properties.size() + 1, 3);
        setTableWidth(table);
        setHeaderRow(table, "Field", "Type", "Description");
        int rowIdx = 1;
        for (Map.Entry<String, Object> propEntry : properties.entrySet()) {
            XWPFTableRow row = table.getRow(rowIdx++);
            Map<String, Object> prop = (Map<String, Object>) propEntry.getValue();
            setCell(row, 0, propEntry.getKey());
            setCell(row, 1, schemaTypeStr(prop));
            setCell(row, 2, (String) prop.get("description"));
        }
        doc.createParagraph();
    }

    // ==================== 工具方法 ====================

    private void addHeading(XWPFDocument doc, String text, int fontSize, boolean bold, String color) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(200);
        p.setSpacingAfter(100);
        addRun(p, text, fontSize, bold, color);
    }

    private void addSubHeading(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(100);
        addRun(p, text, 11, true, "333333");
    }

    private void addRun(XWPFParagraph p, String text, int fontSize, boolean bold, String color) {
        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontSize(fontSize);
        run.setBold(bold);
        if (color != null) {
            run.setColor(color);
        }
        run.setFontFamily("Microsoft YaHei");
    }

    private void setTableWidth(XWPFTable table) {
        CTTblWidth width = table.getCTTbl().addNewTblPr().addNewTblW();
        width.setType(STTblWidth.DXA);
        width.setW(BigInteger.valueOf(9000));
    }

    private void setHeaderRow(XWPFTable table, String... headers) {
        XWPFTableRow header = table.getRow(0);
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = header.getCell(i);
            cell.setColor("2E5C8A");
            XWPFParagraph p = cell.getParagraphArray(0);
            if (p == null) {
                p = cell.addParagraph();
            }
            XWPFRun run = p.createRun();
            run.setText(headers[i]);
            run.setBold(true);
            run.setColor("FFFFFF");
            run.setFontSize(10);
            run.setFontFamily("Microsoft YaHei");
        }
    }

    private void setCell(XWPFTableRow row, int col, String value) {
        XWPFTableCell cell = row.getCell(col);
        XWPFParagraph p = cell.getParagraphArray(0);
        if (p == null) {
            p = cell.addParagraph();
        }
        XWPFRun run = p.createRun();
        run.setText(value != null ? value : "");
        run.setFontSize(10);
        run.setFontFamily("Microsoft YaHei");
    }

    @SuppressWarnings("unchecked")
    private String schemaTypeStr(Map<String, Object> schema) {
        if (schema == null) {
            return "-";
        }
        String type = (String) schema.get("type");
        String format = (String) schema.get("format");
        String ref = (String) schema.get("$ref");

        if (ref != null) {
            int idx = ref.lastIndexOf('/');
            return idx >= 0 ? ref.substring(idx + 1) : ref;
        }
        if ("array".equals(type)) {
            Map<String, Object> items = (Map<String, Object>) schema.get("items");
            return "array<" + schemaTypeStr(items) + ">";
        }
        if (type == null) {
            return "-";
        }
        return format != null ? type + "(" + format + ")" : type;
    }

    private String methodColor(String method) {
        return switch (method.toLowerCase()) {
            case "get" -> "2E7D32";
            case "post" -> "1565C0";
            case "put" -> "E65100";
            case "delete" -> "C62828";
            default -> "616161";
        };
    }

    // ==================== 内部数据结构 ====================

    private record OperationInfo(String path, String method, Map<String, Object> operation) {}
}
