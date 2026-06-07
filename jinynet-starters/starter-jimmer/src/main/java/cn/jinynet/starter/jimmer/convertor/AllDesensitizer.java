package cn.jinynet.starter.jimmer.convertor;

import org.babyfish.jimmer.jackson.Converter;
import org.jetbrains.annotations.NotNull;

/**
 * 全字段脱敏转换器
 * <p>
 * 将输出值替换为固定掩码 "*********"，适用于密码等敏感字段。
 * 可作为 Jimmer 实体的 @Converter 注解值使用。
 *
 * @author jinty
 * @since 1.0
 */
public class AllDesensitizer implements Converter<String, String> {

    /**
     * 输出时脱敏：替换为掩码
     */
    @Override
    public @NotNull String output(@NotNull String value) {
        return "*********";
    }

    /**
     * 输入时不处理
     */
    @Override
    public @NotNull String input(@NotNull String jsonValue) {
        return Converter.super.input(jsonValue);
    }
}
