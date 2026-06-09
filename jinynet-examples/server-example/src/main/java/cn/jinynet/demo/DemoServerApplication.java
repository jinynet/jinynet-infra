package cn.jinynet.demo;

import lombok.extern.slf4j.Slf4j;
import org.babyfish.jimmer.client.EnableImplicitApi;
import org.babyfish.jimmer.sql.EnableDtoGeneration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 *
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@EnableDtoGeneration
@EnableImplicitApi
@SpringBootApplication
public class DemoServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoServerApplication.class, args);
        log.info("启动成功");
        log.info("接口文档：http://localhost:8080/openapi.html");
    }
}
