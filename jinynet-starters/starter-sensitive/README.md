# starter-sensitive

Spring Boot 敏感数据脱敏组件，提供注解、AOP 切面、Jackson 序列化、静态工具类四种脱敏方式，支持权限控制与审计日志。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>cn.jinynet</groupId>
    <artifactId>starter-sensitive</artifactId>
    <version>${lastest-version}</version>
</dependency>
```

引入依赖后自动生效，无需额外配置。

---

## 使用方式

组件提供三种使用场景：

### 方式一：AOP 切面（@Sensitive + @SensitiveField）

在 Controller 方法上标注 `@Sensitive`，在返回对象的字段上标注 `@SensitiveField`。

```java
// 返回的 DTO
public class UserDTO {
    @SensitiveField(type = SensitiveTypeEnum.PHONE)
    private String phone;

    @SensitiveField(type = SensitiveTypeEnum.ID_CARD)
    private String idCard;

    private String nickname;  // 非敏感字段，不影响
}

// Controller
@Sensitive(mode = SensitiveModeEnum.DESENSITIZE)
@GetMapping("/user")
public UserDTO getUser() { ... }
```

**模式说明**：

| 模式 | 行为 |
|------|------|
| `DESENSITIZE`（默认） | 始终返回脱敏后的值 |
| `VIEW_PLAIN` | 根据 `checkPermission` + `PermissionHandler` 判断：有权限返回明文，无权限返回脱敏文本 |

支持递归处理嵌套对象、集合、数组。

### 方式二：Jackson 序列化（@SensitiveJson）

在字段上使用 `@SensitiveJson`，序列化为 JSON 时自动脱敏。适合查询接口直接返回实体的场景。

```java
public class UserDTO {
    @SensitiveJson(type = SensitiveTypeEnum.PHONE)
    private String phone;

    @SensitiveJson(type = SensitiveTypeEnum.ID_CARD)
    private String idCard;
}
```

### 方式三：静态工具类（SensitiveProcessor）

在业务代码中直接调用。

```java
// 按类型脱敏
String masked = SensitiveProcessor.desensitize("13812341234", SensitiveTypeEnum.PHONE);
// 结果: 138******1234

// Lambda 自定义
String masked = SensitiveProcessor.desensitize("secret", s -> s.replaceAll(".", "*"));

// 处理整个对象（需传入权限上下文）
SensitiveProcessor.processObject(userDTO, SensitiveModeEnum.DESENSITIZE, false, context);
```

---

## 内置脱敏算法

| 类型 | 规则 | 示例 |
|------|------|------|
| `PHONE` | 保留前3后4 | `13812341234` → `138******1234` |
| `ID_CARD` | 保留前6后4 | `320106199001011234` → `320106********1234` |
| `EMAIL` | 保留首尾各2字符 | `abcedf@xx.com` → `ab******cd@xx.com` |
| `REAL_NAME` | 保留首尾字 | `张三` → `张*` / `张三丰` → `张*丰` |
| `BANK_CARD` | 保留前6后4 | `6222021234561234` → `622202******1234` |
| `CUSTOM` | 自定义 | 需配合 `SensitiveHandler` |

---

## SPI 扩展

### 注册自定义脱敏规则

实现 `SensitiveHandler` 接口并注册为 Spring Bean，组件会自动发现并注册。

```java
@Component
public class AddressHandler implements SensitiveHandler {
    @Override
    public String desensitize(String original) {
        return original.length() > 6 
            ? original.substring(0, 6) + "******" 
            : original;
    }
}
```

### Jackson 序列化中自定义脱敏

使用 `@SensitiveJson` 的 `handler` 属性，实现 `SensitiveHandler` 接口。

```java
public class MyCustomHandler implements SensitiveHandler {
    @Override
    public String desensitize(String value) {
        return value.replaceAll("\\d", "*");
    }
}

public class DTO {
    @SensitiveJson(type = SensitiveTypeEnum.CUSTOM, handler = MyCustomHandler.class)
    private String secret;
}
```

### 自定义权限检查

实现 `PermissionHandler` 并注册为 Spring Bean。

```java
@Component
public class MyPermissionHandler implements PermissionHandler {
    @Override
    public boolean hasPermission(SensitiveContext context) {
        Long operatorId = context.getOperatorId();
        // 自定义权限逻辑
        return operatorId != null && checkPrivilege(operatorId, context.getBizType());
    }
}
```

### 自定义审计日志

实现 `LogHandler` 并注册为 Spring Bean。

```java
@Component
public class MyLogHandler implements LogHandler {
    @Override
    public void log(SensitiveContext context, boolean success) {
        // 写入数据库或外部日志系统
    }
}
```

---

## 注解说明

### @Sensitive

方法级注解，启用 AOP 脱敏。

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `mode` | `SensitiveModeEnum` | `DESENSITIZE` | 脱敏模式 |
| `bizType` | `String` | `""` | 业务类型标识 |
| `checkPermission` | `boolean` | `true` | 是否检查权限（false 时跳过权限检查） |

### @SensitiveField

字段级注解，标记需要 AOP 脱敏的字段。

| 属性 | 类型 | 说明 |
|------|------|------|
| `type` | `SensitiveTypeEnum` | 敏感数据类型（必填） |

### @SensitiveJson

字段级注解，Jackson 序列化时自动脱敏。

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `type` | `SensitiveTypeEnum` | `CUSTOM` | 敏感数据类型 |
| `handler` | `Class<? extends SensitiveHandler>` | `DefaultCustomHandler.class` | 自定义处理器（type=CUSTOM 时使用） |

---

## 架构概览
