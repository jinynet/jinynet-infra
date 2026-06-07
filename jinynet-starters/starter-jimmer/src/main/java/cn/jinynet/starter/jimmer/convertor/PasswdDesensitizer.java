package cn.jinynet.starter.jimmer.convertor;

import org.babyfish.jimmer.jackson.Converter;
import org.jetbrains.annotations.NotNull;

/**
 * 密码脱敏转换器
 * <p>
 * 将密码字段替换为固定掩码 "*********"。
 * 可作为 Jimmer 实体的 @Converter 注解值使用。
 *
 * @author jinty
 * @since 1.0
 */
public class PasswdDesensitizer implements Converter<String, String> {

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
