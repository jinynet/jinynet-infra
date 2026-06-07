package cn.jinynet.starter.web.handler;

import org.jetbrains.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;

/**
 * 分号分隔符转换器
 *
 * @author jinty
 */
public class SemicolonToArrayConverter implements Converter<String, String[]> {
    @Override
    public String[] convert(@Nullable String source) {
        if (source == null || source.isEmpty()) {
            return new String[0];
        }
        return source.split(";");
    }
}
