package cn.jinynet.starter.sensitive.handler;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.spi.impl.DefaultBankCardHandler;
import cn.jinynet.starter.sensitive.spi.impl.DefaultEmailHandler;
import cn.jinynet.starter.sensitive.spi.impl.DefaultRealNameHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 默认处理器测试
 *
 * @author jinty
 * @since 1.0
 */
@DisplayName("默认处理器测试")
class DefaultHandlersTest {

    @Test
    @DisplayName("手机号默认处理器")
    void defaultPhoneHandler() {
        SensitiveHandler handler = new DefaultPhoneHandler();
        assertEquals("138****5678", handler.desensitize("13812345678"));
        assertNull(handler.desensitize(null));
    }

    @Test
    @DisplayName("身份证默认处理器")
    void defaultIdCardHandler() {
        SensitiveHandler handler = new DefaultIdCardHandler();
        assertEquals("110101********1234", handler.desensitize("110101199001011234"));
        assertNull(handler.desensitize(null));
    }

    @Test
    @DisplayName("邮箱默认处理器")
    void defaultEmailHandler() {
        SensitiveHandler handler = new DefaultEmailHandler();
        assertEquals("te******@example.com", handler.desensitize("test@example.com"));
        assertNull(handler.desensitize(null));
    }

    @Test
    @DisplayName("姓名默认处理器")
    void defaultRealNameHandler() {
        SensitiveHandler handler = new DefaultRealNameHandler();
        assertEquals("张*", handler.desensitize("张三"));
        assertEquals("张*丰", handler.desensitize("张三丰"));
        assertNull(handler.desensitize(null));
    }

    @Test
    @DisplayName("银行卡默认处理器")
    void defaultBankCardHandler() {
        SensitiveHandler handler = new DefaultBankCardHandler();
        assertEquals("622202******0123", handler.desensitize("6222021234567890123"));
        assertNull(handler.desensitize(null));
    }
}
