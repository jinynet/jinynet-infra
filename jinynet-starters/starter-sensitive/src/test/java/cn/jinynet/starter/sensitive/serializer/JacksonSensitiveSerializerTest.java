package cn.jinynet.starter.sensitive.serializer;

import cn.jinynet.starter.sensitive.annotation.SensitiveJson;
import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Jackson 序列化脱敏测试
 *
 * @author jinty
 * @since 1.0
 */
@DisplayName("Jackson 序列化脱敏测试")
class JacksonSensitiveSerializerTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @Test
    @DisplayName("手机号脱敏序列化")
    void serialize_phone() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setPhone("13812345678");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"phone\":\"138****5678\""));
    }

    @Test
    @DisplayName("邮箱脱敏序列化")
    void serialize_email() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setEmail("test@example.com");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"email\":\"te******@example.com\""));
    }

    @Test
    @DisplayName("身份证脱敏序列化")
    void serialize_idCard() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setIdCard("110101199001011234");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"idCard\":\"110101********1234\""));
    }

    @Test
    @DisplayName("姓名脱敏序列化")
    void serialize_realName() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setName("张三");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"name\":\"张*\""));
    }

    @Test
    @DisplayName("银行卡脱敏序列化")
    void serialize_bankCard() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setBankCard("6222021234567890123");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"bankCard\":\"622202******0123\""));
    }

    @Test
    @DisplayName("自定义脱敏处理器序列化")
    void serialize_custom_handler() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setCustomField("自定义内容");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"customField\":\"[已脱敏]自定义内容\""));
    }

    @Test
    @DisplayName("null 值脱敏序列化")
    void serialize_null_values() throws Exception {
        TestDTO dto = new TestDTO();

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"phone\":null"));
        assertTrue(json.contains("\"email\":null"));
    }

    @Test
    @DisplayName("多字段组合脱敏序列化")
    void serialize_multiple_fields() throws Exception {
        TestDTO dto = new TestDTO();
        dto.setPhone("13812345678");
        dto.setEmail("test@example.com");
        dto.setName("张三丰");

        String json = objectMapper.writeValueAsString(dto);
        assertTrue(json.contains("\"phone\":\"138****5678\""));
        assertTrue(json.contains("\"email\":\"te******@example.com\""));
        assertTrue(json.contains("\"name\":\"张*丰\""));
    }

    /**
     * 测试 DTO
     */
    static class TestDTO {
        @SensitiveJson(type = SensitiveTypeEnum.PHONE)
        private String phone;

        @SensitiveJson(type = SensitiveTypeEnum.EMAIL)
        private String email;

        @SensitiveJson(type = SensitiveTypeEnum.ID_CARD)
        private String idCard;

        @SensitiveJson(type = SensitiveTypeEnum.REAL_NAME)
        private String name;

        @SensitiveJson(type = SensitiveTypeEnum.BANK_CARD)
        private String bankCard;

        @SensitiveJson(type = SensitiveTypeEnum.CUSTOM, handler = CustomHandler.class)
        private String customField;

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getIdCard() { return idCard; }
        public void setIdCard(String idCard) { this.idCard = idCard; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getBankCard() { return bankCard; }
        public void setBankCard(String bankCard) { this.bankCard = bankCard; }

        public String getCustomField() { return customField; }
        public void setCustomField(String customField) { this.customField = customField; }
    }

    /**
     * 自定义脱敏处理器
     */
    static class CustomHandler implements SensitiveHandler {
        @Override
        public String desensitize(String value) {
            return value == null ? null : "[已脱敏]" + value;
        }
    }
}
