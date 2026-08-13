package com.example.scalar.doc;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;

/**
 * 文档控制器
 * <p>
 * 提供以下端点：
 * <ul>
 *   <li>{@code /openapi.json} — 返回 OpenAPI 3.0 JSON 规范</li>
 *   <li>{@code /docs} — 返回 Scalar UI 页面，渲染 API 文档</li>
 *   <li>{@code /doc/download/docx} — 下载 DOCX 格式接口文档</li>
 * </ul>
 *
 * <p>访问 {@code /} 会自动重定向到 {@code /docs}。
 *
 * @author example
 */
@Controller
public class DocController {

    private final OpenApiConverter openApiConverter;
    private final DocxGenerator docxGenerator;

    public DocController(OpenApiConverter openApiConverter, DocxGenerator docxGenerator) {
        this.openApiConverter = openApiConverter;
        this.docxGenerator = docxGenerator;
    }

    /**
     * 根路径重定向到文档页面
     */
    @GetMapping("/")
    public String root() {
        return "redirect:/docs";
    }

    /**
     * OpenAPI 3.0 JSON 端点
     */
    @GetMapping(value = "/openapi.json", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public String openApiJson() {
        return openApiConverter.getOpenApiJson();
    }

    /**
     * Scalar UI 页面
     * <p>
     * 通过 CDN 加载 Scalar API Reference，指向 {@code /openapi.json}。
     */
    @GetMapping("/docs")
    @ResponseBody
    public String docs() {
        return """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                    <meta charset="utf-8" />
                    <meta name="viewport" content="width=device-width, initial-scale=1" />
                    <title>API Documentation</title>
                </head>
                <body>
                    <noscript>需要 JavaScript 才能查看此页面。</noscript>
                    <!-- Scalar API Reference: 通过 data-url 指向 OpenAPI JSON -->
                    <script
                        id="api-reference"
                        data-url="/openapi.json"
                    ></script>
                    <script src="https://cdn.jsdelivr.net/npm/@scalar/api-reference"></script>
                </body>
                </html>
                """;
    }

    /**
     * 下载 DOCX 格式接口文档
     * <p>
     * 从 OpenAPI 结构生成完整的 Word 文档，包含：
     * <ul>
     *   <li>封面标题与版本信息</li>
     *   <li>按服务分组的接口列表（方法 + 路径 + 参数表 + 响应表）</li>
     *   <li>数据模型定义（字段名 + 类型 + 描述）</li>
     * </ul>
     */
    @GetMapping("/doc/download/docx")
    public ResponseEntity<byte[]> downloadDocx() throws IOException {
        byte[] docx = docxGenerator.generate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=api-documentation.docx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(docx);
    }
}
