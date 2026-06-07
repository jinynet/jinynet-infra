package cn.jinynet.starter.jimmer.convertor;

import cn.hutool.core.util.DesensitizedUtil;
import org.babyfish.jimmer.jackson.Converter;
import org.jetbrains.annotations.NotNull;

/**
 * 手机号脱敏转换器
 * <p>
 * 将手机号中间四位替换为星号，如 138****1234。
 * 可作为 Jimmer 实体的 @Converter 注解值使用。
 *
 * @author jinty
 * @since 1.0
 */
public class PhoneDesensitizer implements Converter<String, String> {

    /**
     * 输出时脱敏：如 138****1234
     */
    @Override
    public @NotNull String output(@NotNull String value) {
        return DesensitizedUtil.mobilePhone(value);
    }

    /**
     * 输入时不处理
     */
    @Override
    public @NotNull String input(@NotNull String value) {
        return value;
    }
}
