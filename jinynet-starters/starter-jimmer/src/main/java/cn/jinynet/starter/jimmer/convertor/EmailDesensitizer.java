package cn.jinynet.starter.jimmer.convertor;

import cn.hutool.core.util.DesensitizedUtil;
import org.babyfish.jimmer.jackson.Converter;
import org.jetbrains.annotations.NotNull;

/**
 * 邮箱脱敏转换器
 * <p>
 * 将邮箱地址中间部分替换为星号，保留首字母和域名。
 * 可作为 Jimmer 实体的 @Converter 注解值使用。
 *
 * @author jinty
 * @since 1.0
 */
public class EmailDesensitizer implements Converter<String, String> {

    /**
     * 输出时脱敏：如 j***@example.com
     */
    @Override
    public @NotNull String output(@NotNull String value) {
        return DesensitizedUtil.email(value);
    }

    /**
     * 输入时不处理
     */
    @Override
    public @NotNull String input(@NotNull String jsonValue) {
        return jsonValue;
    }
}
