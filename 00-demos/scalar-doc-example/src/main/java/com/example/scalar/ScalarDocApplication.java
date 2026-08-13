package com.example.scalar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Scalar API Documentation 示例应用
 * <p>
 * 启动后访问：
 * <ul>
 *   <li>http://localhost:8080/docs — Scalar UI 接口文档</li>
 *   <li>http://localhost:8080/openapi.json — OpenAPI 3.0 JSON</li>
 *   <li>http://localhost:8080/users — 用户管理 API</li>
 *   <li>http://localhost:8080/orders — 订单管理 API</li>
 * </ul>
 *
 * @author example
 */
@SpringBootApplication
public class ScalarDocApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScalarDocApplication.class, args);
    }
}
