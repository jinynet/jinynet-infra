package cn.jinynet.starter.sensitive.core;

import cn.jinynet.starter.sensitive.types.SensitiveModeEnum;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * SensitiveProcessor 工具类测试
 *
 * @author jinty
 * @since 1.0
 */
@DisplayName("SensitiveProcessor 工具类测试")
class SensitiveProcessorTest {

    @Test
    @DisplayName("脱敏处理 - 手机号")
    void desensitize_phone() {
        assertEquals("138****5678", SensitiveProcessor.desensitize("13812345678", SensitiveTypeEnum.PHONE));
        assertNull(null, SensitiveProcessor.desensitize(null, SensitiveTypeEnum.PHONE));
    }

    @Test
    @DisplayName("脱敏处理 - 身份证")
    void desensitize_idCard() {
        assertEquals("110101********1234", SensitiveProcessor.desensitize("110101199001011234", SensitiveTypeEnum.ID_CARD));
        assertNull(SensitiveProcessor.desensitize(null, SensitiveTypeEnum.ID_CARD));
    }

    @Test
    @DisplayName("脱敏处理 - 邮箱")
    void desensitize_email() {
        assertEquals("ab******@example.com", SensitiveProcessor.desensitize("abc@example.com", SensitiveTypeEnum.EMAIL));
        assertNull(SensitiveProcessor.desensitize(null, SensitiveTypeEnum.EMAIL));
    }

    @Test
    @DisplayName("脱敏处理 - 姓名")
    void desensitize_realName() {
        assertEquals("张*", SensitiveProcessor.desensitize("张三", SensitiveTypeEnum.REAL_NAME));
        assertEquals("张*丰", SensitiveProcessor.desensitize("张三丰", SensitiveTypeEnum.REAL_NAME));
        assertNull(SensitiveProcessor.desensitize(null, SensitiveTypeEnum.REAL_NAME));
    }

    @Test
    @DisplayName("脱敏处理 - 银行卡")
    void desensitize_bankCard() {
        assertEquals("622202******0123", SensitiveProcessor.desensitize("6222021234567890123", SensitiveTypeEnum.BANK_CARD));
        assertNull(SensitiveProcessor.desensitize(null, SensitiveTypeEnum.BANK_CARD));
    }

    @Test
    @DisplayName("脱敏处理 - 自定义类型返回原值")
    void desensitize_custom() {
        assertEquals("原值", SensitiveProcessor.desensitize("原值", SensitiveTypeEnum.CUSTOM));
        assertEquals("test", SensitiveProcessor.desensitize("test", SensitiveTypeEnum.CUSTOM));
    }

    @Test
    @DisplayName("Lambda 函数脱敏 - 正常函数")
    void desensitize_with_lambda() {
        String result = SensitiveProcessor.desensitize("13812345678",
                value -> value != null && value.length() == 11
                        ? value.substring(0, 3) + "****" + value.substring(7)
                        : "******");
        assertEquals("138****5678", result);
    }

    @Test
    @DisplayName("Lambda 函数脱敏 - null 值处理")
    void desensitize_with_lambda_null() {
        String result = SensitiveProcessor.desensitize(null, value -> value == null ? "空值" : "非空");
        assertNull(result);
    }

    @Test
    @DisplayName("对象脱敏处理 - 单个对象")
    void processObject_single() {
        TestUser user = new TestUser();
        user.setName("张三");
        user.setPhone("13812345678");
        user.setEmail("test@example.com");

        SensitiveProcessor.processObject(user, SensitiveModeEnum.DESENSITIZE, true, null);

        assertEquals("张*", user.getName());
        assertEquals("138****5678", user.getPhone());
        assertEquals("te******@example.com", user.getEmail());
    }

    @Test
    @DisplayName("对象脱敏处理 - 集合")
    void processObject_list() {
        TestUser user1 = new TestUser();
        user1.setName("张三");
        user1.setPhone("13812345678");

        TestUser user2 = new TestUser();
        user2.setName("李四");
        user2.setPhone("15987654321");

        java.util.List<TestUser> users = java.util.List.of(user1, user2);
        SensitiveProcessor.processObject(users, SensitiveModeEnum.DESENSITIZE, true, null);

        assertEquals("张*", user1.getName());
        assertEquals("138****5678", user1.getPhone());
        assertEquals("李*", user2.getName());
        assertEquals("159****4321", user2.getPhone());
    }

    /**
     * 测试用的用户实体
     */
    @Getter
    @Setter
    static class TestUser {
        @cn.jinynet.starter.sensitive.annotation.SensitiveField(type = SensitiveTypeEnum.REAL_NAME)
        private String name;

        @cn.jinynet.starter.sensitive.annotation.SensitiveField(type = SensitiveTypeEnum.PHONE)
        private String phone;

        @cn.jinynet.starter.sensitive.annotation.SensitiveField(type = SensitiveTypeEnum.EMAIL)
        private String email;
    }
}
