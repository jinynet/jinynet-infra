package cn.jinynet.starter.sensitive.utils;

/**
 * 敏感信息工具类
 *
 * @author jinty
 * @since 1.0
 */
public class SensitiveUtil {

    public static final String ALL_MASK = "******";

    /**
     * 邮箱：@前2位
     */
    public static String email(String email) {
        if (email == null) return null;
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) return ALL_MASK;

        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex);

        if (localPart.length() <= 2) {
            return "**" + domainPart;
        }

        return localPart.substring(0, 2) + "******" + domainPart;
    }

    /**
     * 手机号：前3后4
     */
    public static String phone(String phone) {
        if (phone == null) return null;
        if (phone.length() != 11) return ALL_MASK;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 身份证：前6后4
     */
    public static String idCard(String idCard) {
        if (idCard == null) return null;
        if (idCard.length() < 10) return ALL_MASK;
        int length = idCard.length();
        return idCard.substring(0, 6) + "********" + idCard.substring(length - 4);
    }

    /**
     * 姓名：张* / 李*华
     */
    public static String realName(String name) {
        if (name == null) return null;
        if (name.length() <= 1) return ALL_MASK;
        return name.charAt(0) + "*" + (name.length() > 2 ? name.substring(name.length() - 1) : "");
    }


    /**
     * 银行卡：前6后4
     */
    public static String bankCard(String card) {
        if (card == null) return null;
        if (card.length() < 10) return ALL_MASK;
        int length = card.length();
        return card.substring(0, 6) + "******" + card.substring(length - 4);
    }
}
