package cn.jinynet.starter.file.autoconfigure;

import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * 文件存储自动配置类
 * <p>
 * 通过 {@link EnableFileStorage} 启用 X-File-Storage 的 Spring 集成，
 * 自动注册文件存储相关的 Bean。业务模块通过 application.yml 配置具体的存储平台。
 *
 * <h3>使用方式</h3>
 * 引入 starter-file 依赖后，在 application.yml 中配置存储平台：
 * <pre>{@code
 * dromara:
 *   x-file-storage:
 *     default-platform: local-plus-1
 *     local-plus:
 *       - platform: local-plus-1
 *         enable-storage: true
 *         base-path: ./uploads/
 *         domain: http://localhost:8080
 * }</pre>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
@AutoConfiguration
@EnableFileStorage
public class FileAutoConfiguration {
}
