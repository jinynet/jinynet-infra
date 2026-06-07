package cn.jinynet.starter.web.types.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * 安全头配置
 *
 * @author Jinynet
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".security-headers")
public class SecurityHeadersProperties {
    /**
     * 是否启用安全头
     */
    private boolean enable = true;

    /**
     * 需要排除的路径
     */
    private List<String> excludePaths = new ArrayList<>();

    /**
     * CSP 配置
     */
    private CspConfig csp = new CspConfig();

    /**
     * HSTS 配置
     */
    private HstsConfig hsts = new HstsConfig();

    /**
     * 其他安全头配置
     */
    private OtherHeadersConfig other = new OtherHeadersConfig();

    @Data
    public static class CspConfig {
        /**
         * 是否启用 CSP
         */
        private boolean enable = true;

        /**
         * CSP 模式：report-only 或 enforce
         */
        private String mode = "enforce";

        /**
         * default-src 指令
         */
        private String defaultSrc = "'self'";

        /**
         * script-src 指令
         */
        private String scriptSrc = "'self' 'unsafe-inline' 'unsafe-eval'";

        /**
         * style-src 指令
         */
        private String styleSrc = "'self' 'unsafe-inline'";

        /**
         * img-src 指令
         */
        private String imgSrc = "'self' data: blob:";

        /**
         * font-src 指令
         */
        private String fontSrc = "'self' data:";

        /**
         * connect-src 指令
         */
        private String connectSrc = "'self'";

        /**
         * frame-ancestors 指令
         */
        private String frameAncestors = "'none'";

        /**
         * object-src 指令
         */
        private String objectSrc = "'none'";

        /**
         * base-uri 指令
         */
        private String baseUri = "'self'";

        /**
         * form-action 指令
         */
        private String formAction = "'self'";

        /**
         * require-trusted-types-for 指令
         */
        private String requireTrustedTypesFor = "";

        /**
         * 自定义指令（用于覆盖或添加其他指令）
         */
        private String customDirectives = "";
    }

    @Data
    public static class HstsConfig {
        /**
         * 是否启用 HSTS
         */
        private boolean enable = true;

        /**
         * max-age（秒）
         */
        private long maxAge = 31536000L;

        /**
         * includeSubDomains
         */
        private boolean includeSubDomains = true;

        /**
         * preload
         */
        private boolean preload = false;
    }

    @Data
    public static class OtherHeadersConfig {
        /**
         * X-Frame-Options
         */
        private String xFrameOptions = "DENY";

        /**
         * X-Content-Type-Options
         */
        private String xContentTypeOptions = "nosniff";

        /**
         * X-XSS-Protection
         */
        private String xXssProtection = "1; mode=block";

        /**
         * Referrer-Policy
         */
        private String referrerPolicy = "strict-origin-when-cross-origin";

        /**
         * Cross-Origin-Opener-Policy (COOP)
         */
        private String crossOriginOpenerPolicy = "same-origin";

        /**
         * Cross-Origin-Embedder-Policy (COEP)
         */
        private String crossOriginEmbedderPolicy = "";

        /**
         * Cross-Origin-Resource-Policy (CORP)
         */
        private String crossOriginResourcePolicy = "";

        /**
         * Permissions-Policy
         */
        private String permissionsPolicy = "geolocation=(), microphone=(), camera=()";
    }
}
