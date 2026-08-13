package com.example.apt.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Javadoc 文档解析器
 * <p>
 * 将原始 Javadoc 文本解析为结构化的 Doc 对象，包含：
 * <ul>
 *   <li>{@code value} — 主描述文本</li>
 *   <li>{@code parameterValueMap} — @param 参数描述</li>
 *   <li>{@code returnValue} — @return 返回值描述</li>
 *   <li>{@code throwsValueMap} — @throws 异常描述</li>
 * </ul>
 *
 * <p>解析采用逐行状态机模式，参考 Jimmer 的 Doc.parse() 实现：</p>
 * <ol>
 *   <li>遇到 {@code @param <name> <text>} 行 → 切换到 param 状态</li>
 *   <li>遇到 {@code @return <text>} 行 → 切换到 return 状态</li>
 *   <li>遇到 {@code @throws <type> <text>} 行 → 切换到 throws 状态</li>
 *   <li>遇到其他 {@code @xxx} 行 → 进入 ignored 状态（跳过）</li>
 *   <li>普通文本行 → 根据当前状态追加到对应的 StringBuilder</li>
 * </ol>
 *
 * @author example
 */
public class Doc {

    private final String value;
    private final Map<String, String> parameterValueMap;
    private final String returnValue;
    private final Map<String, String> throwsValueMap;

    private Doc(
            String value,
            Map<String, String> parameterValueMap,
            String returnValue,
            Map<String, String> throwsValueMap
    ) {
        this.value = value;
        this.parameterValueMap = parameterValueMap == null || parameterValueMap.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(parameterValueMap);
        this.returnValue = returnValue;
        this.throwsValueMap = throwsValueMap == null || throwsValueMap.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(throwsValueMap);
    }

    /** 构造一个仅含主描述的 Doc（用于参数级文档） */
    public Doc(String value) {
        this(value, null, null, null);
    }

    public String getValue() {
        return value;
    }

    public Map<String, String> getParameterValueMap() {
        return parameterValueMap;
    }

    public String getReturnValue() {
        return returnValue;
    }

    public Map<String, String> getThrowsValueMap() {
        return throwsValueMap;
    }

    /** 获取参数的 Javadoc 描述 */
    public static String paramOf(Doc doc, String paramName) {
        return doc != null ? doc.parameterValueMap.get(paramName) : null;
    }

    /** 获取返回值的 Javadoc 描述 */
    public static String returnOf(Doc doc) {
        return doc != null ? doc.returnValue : null;
    }

    /** 获取主描述文本，null 安全 */
    public static String valueOf(Doc doc) {
        return doc != null ? doc.value : null;
    }

    /**
     * 解析 Javadoc 文本为 Doc 对象
     * <p>
     * 核心方法，采用逐行状态机解析。
     *
     * @param doc 原始 Javadoc 文本（来自 Elements.getDocComment()）
     * @return 解析后的 Doc 对象，如果输入为 null 或空则返回 null
     */
    public static Doc parse(String doc) {
        if (doc != null) {
            doc = doc.trim();
        }
        if (doc == null || doc.isEmpty()) {
            return null;
        }

        Builder builder = new Builder();
        try (BufferedReader reader = new BufferedReader(new StringReader(doc))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int start = indexOfNonWhiteSpace(line, 0);
                if (start == -1) {
                    builder.append(line);
                    continue;
                }

                if (line.startsWith("@param", start) && line.length() > start + 6
                        && Character.isWhitespace(line.charAt(start + 6))) {
                    // @param <name> <description>
                    int nameBegin = indexOfNonWhiteSpace(line, start + 6);
                    if (nameBegin != -1) {
                        int nameEnd = indexOfWhiteSpace(line, nameBegin + 1);
                        if (nameEnd == -1) {
                            builder.switchToParam(line.substring(nameBegin));
                        } else {
                            builder.switchToParam(line.substring(nameBegin, nameEnd));
                            int rest = indexOfNonWhiteSpace(line, nameEnd);
                            builder.append(rest != -1 ? line.substring(rest) : "");
                        }
                    }
                } else if (line.startsWith("@return", start) && line.length() > start + 7
                        && Character.isWhitespace(line.charAt(start + 7))) {
                    // @return <description>
                    int begin = indexOfNonWhiteSpace(line, start + 7);
                    builder.switchToReturn();
                    builder.append(begin != -1 ? line.substring(begin) : "");
                } else if (line.startsWith("@throws", start) && line.length() > start + 7
                        && Character.isWhitespace(line.charAt(start + 7))) {
                    // @throws <exceptionType> <description>
                    int typeBegin = indexOfNonWhiteSpace(line, start + 7);
                    if (typeBegin != -1) {
                        int typeEnd = indexOfWhiteSpace(line, typeBegin + 1);
                        if (typeEnd == -1) {
                            builder.switchToThrows(line.substring(typeBegin));
                        } else {
                            builder.switchToThrows(line.substring(typeBegin, typeEnd));
                            int rest = indexOfNonWhiteSpace(line, typeEnd);
                            builder.append(rest != -1 ? line.substring(rest) : "");
                        }
                    }
                } else if (line.startsWith("@", start)) {
                    // 其他 Javadoc 标签（@see, @since, @author 等）→ 忽略
                    builder.switchToIgnored();
                } else {
                    // 普通文本行，清理行首的 * 或空格
                    if (line.charAt(0) <= ' ') {
                        builder.append(line.substring(1));
                    } else {
                        builder.append(line);
                    }
                }
            }
        } catch (IOException e) {
            throw new AssertionError("Cannot parse documentation comment", e);
        }
        return builder.build();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (value != null) {
            sb.append(value).append('\n');
        }
        for (Map.Entry<String, String> e : parameterValueMap.entrySet()) {
            sb.append("@param ").append(e.getKey()).append(' ').append(e.getValue()).append('\n');
        }
        for (Map.Entry<String, String> e : throwsValueMap.entrySet()) {
            sb.append("@throws ").append(e.getKey()).append(' ').append(e.getValue()).append('\n');
        }
        if (returnValue != null) {
            sb.append("@return ").append(returnValue).append('\n');
        }
        return sb.toString();
    }

    // ==================== 工具方法 ====================

    private static int indexOfNonWhiteSpace(String line, int start) {
        for (int i = start; i < line.length(); i++) {
            if (line.charAt(i) > ' ') {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfWhiteSpace(String line, int start) {
        for (int i = start; i < line.length(); i++) {
            if (line.charAt(i) <= ' ') {
                return i;
            }
        }
        return -1;
    }

    // ==================== Builder 状态机 ====================

    private static class Builder {

        private String value;
        private final Map<String, String> parameterValueMap = new LinkedHashMap<>();
        private final Map<String, String> throwsValueMap = new LinkedHashMap<>();
        private String returnValue;

        private String currentParamName;
        private String currentThrowsType;
        private boolean currentReturn;
        private boolean currentIgnored;

        private StringBuilder sb = new StringBuilder();

        void switchToParam(String name) {
            commit();
            this.currentParamName = name != null ? name : "<unknown>";
        }

        void switchToReturn() {
            commit();
            this.currentReturn = true;
        }

        void switchToThrows(String type) {
            commit();
            this.currentThrowsType = type != null ? type : "<unknown>";
        }

        void switchToIgnored() {
            commit();
            this.currentIgnored = true;
        }

        void append(String text) {
            if (!currentIgnored) {
                sb.append(text).append('\n');
            }
        }

        Doc build() {
            commit();
            return new Doc(
                    value != null && !value.isEmpty() ? value.trim() : null,
                    parameterValueMap,
                    returnValue != null && !returnValue.isEmpty() ? returnValue.trim() : null,
                    throwsValueMap
            );
        }

        private void commit() {
            if (sb.length() != 0 && sb.charAt(sb.length() - 1) == '\n') {
                sb.setLength(sb.length() - 1);
            }
            if (currentParamName != null) {
                parameterValueMap.put(currentParamName, sb.toString().trim());
                currentParamName = null;
            } else if (currentThrowsType != null) {
                throwsValueMap.put(currentThrowsType, sb.toString().trim());
                currentThrowsType = null;
            } else if (currentReturn) {
                returnValue = sb.toString().trim();
                currentReturn = false;
            } else if (!currentIgnored) {
                value = sb.toString();
            }
            currentIgnored = false;
            sb = new StringBuilder();
        }
    }
}
