package cn.jinynet.starter.sensitive.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 敏感信息工具类测试
 *
 * @author jinty
 * @since 1.0
 */
@DisplayName("SensitiveUtil 工具类测试")
class SensitiveUtilTest {

    @Test
    @DisplayName("邮箱脱敏 - 正常情况")
    void email_normal() {
        assertEquals("ab******@example.com", SensitiveUtil.email("abc@example.com"));
        assertEquals("us******@test.com", SensitiveUtil.email("user@test.com"));
        assertEquals("te******@mail.org", SensitiveUtil.email("test@mail.org"));
        assertEquals("zh******@gmail.com", SensitiveUtil.email("zhangsan@gmail.com"));
    }

    @Test
    @DisplayName("邮箱脱敏 - 短邮箱")
    void email_short() {
        assertEquals("**@b.c", SensitiveUtil.email("ab@b.c"));
        assertEquals("**@b.c", SensitiveUtil.email("a@b.c"));
    }

    @Test
    @DisplayName("邮箱脱敏 - null和空值")
    void email_null_or_empty() {
        assertNull(SensitiveUtil.email(null));
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.email(""));
    }

    @Test
    @DisplayName("手机号脱敏 - 正常11位手机号")
    void phone_normal() {
        assertEquals("138****5678", SensitiveUtil.phone("13812345678"));
        assertEquals("159****9012", SensitiveUtil.phone("15987659012"));
        assertEquals("186****3456", SensitiveUtil.phone("18612343456"));
    }

    @Test
    @DisplayName("手机号脱敏 - 异常长度")
    void phone_abnormal_length() {
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.phone("1381234"));
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.phone("138123456789"));
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.phone("12345"));
    }

    @Test
    @DisplayName("手机号脱敏 - null值")
    void phone_null() {
        assertNull(SensitiveUtil.phone(null));
    }

    @Test
    @DisplayName("身份证脱敏 - 正常18位身份证")
    void idCard_normal_18() {
        assertEquals("110101********1234", SensitiveUtil.idCard("110101199001011234"));
        assertEquals("440305********5678", SensitiveUtil.idCard("440305198501015678"));
        assertEquals("123456********5678", SensitiveUtil.idCard("123456789012345678"));
    }

    @Test
    @DisplayName("身份证脱敏 - 15位身份证")
    void idCard_normal_15() {
        assertNotNull(SensitiveUtil.idCard("110101990101123"));
    }

    @Test
    @DisplayName("身份证脱敏 - 带X的身份证")
    void idCard_with_x() {
        assertEquals("110101********123X", SensitiveUtil.idCard("11010119900101123X"));
    }

    @Test
    @DisplayName("身份证脱敏 - 异常长度")
    void idCard_abnormal_length() {
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.idCard("123456"));
        assertEquals("123456********7890", SensitiveUtil.idCard("12345678901234567890"));
    }

    @Test
    @DisplayName("身份证脱敏 - null值")
    void idCard_null() {
        assertNull( SensitiveUtil.idCard(null));
    }

    @Test
    @DisplayName("姓名脱敏 - 两个字姓名")
    void realName_two_chars() {
        assertEquals("张*", SensitiveUtil.realName("张三"));
        assertEquals("李*", SensitiveUtil.realName("李四"));
    }

    @Test
    @DisplayName("姓名脱敏 - 三个字姓名")
    void realName_three_chars() {
        assertEquals("张*丰", SensitiveUtil.realName("张三丰"));
        assertEquals("李*华", SensitiveUtil.realName("李德华"));
    }

    @Test
    @DisplayName("姓名脱敏 - 四个字及以上姓名")
    void realName_four_or_more_chars() {
        assertEquals("张*杰", SensitiveUtil.realName("张伟明杰"));
        assertEquals("欧*兰", SensitiveUtil.realName("欧阳若兰"));
    }

    @Test
    @DisplayName("姓名脱敏 - 单字姓名")
    void realName_single_char() {
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.realName("张"));
    }

    @Test
    @DisplayName("姓名脱敏 - null和空值")
    void realName_null_or_empty() {
        assertNull(SensitiveUtil.realName(null));
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.realName(""));
    }

    @Test
    @DisplayName("银行卡脱敏 - 正常银行卡")
    void bankCard_normal() {
        assertEquals("622202******0123", SensitiveUtil.bankCard("6222021234567890123"));
        assertEquals("621700******5678", SensitiveUtil.bankCard("6217001234567895678"));
    }

    @Test
    @DisplayName("银行卡脱敏 - 不同银行")
    void bankCard_different_banks() {
        assertEquals("622848******1234", SensitiveUtil.bankCard("6228481234567891234"));
        assertEquals("621226******9012", SensitiveUtil.bankCard("6212261234567899012"));
    }

    @Test
    @DisplayName("银行卡脱敏 - 异常长度")
    void bankCard_abnormal_length() {
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.bankCard("123456"));
        assertEquals(SensitiveUtil.ALL_MASK, SensitiveUtil.bankCard("123456789"));
    }

    @Test
    @DisplayName("银行卡脱敏 - null值")
    void bankCard_null() {
        assertNull(SensitiveUtil.bankCard(null));
    }

    @Test
    @DisplayName("ALL_MASK 常量验证")
    void all_mask_constant() {
        assertEquals("******", SensitiveUtil.ALL_MASK);
        assertNotNull(SensitiveUtil.ALL_MASK);
    }
}
