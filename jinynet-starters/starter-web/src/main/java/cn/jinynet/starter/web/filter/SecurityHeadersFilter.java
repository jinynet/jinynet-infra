package cn.jinynet.starter.web.filter;

import cn.jinynet.starter.web.types.properties.SecurityHeadersProperties;
import cn.jinynet.starter.web.utils.PathMatcherUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 安全头过滤器，设置 CSP、HSTS 等安全头
 *
 * @author Jinynet
 */
public class SecurityHeadersFilter extends OncePerRequestFilter {

    private final SecurityHeadersProperties properties;

    public SecurityHeadersFilter(SecurityHeadersProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain chain)
            throws ServletException, IOException {

        if (!properties.isEnable()) {
            chain.doFilter(request, response);
            return;
        }

        if (PathMatcherUtil.isExcluded(request, properties.getExcludePaths())) {
            chain.doFilter(request, response);
            return;
        }

        setSecurityHeaders(request, response);
        chain.doFilter(request, response);
    }

    private void setSecurityHeaders(HttpServletRequest request, HttpServletResponse response) {
        SecurityHeadersProperties.CspConfig csp = properties.getCsp();
        SecurityHeadersProperties.HstsConfig hsts = properties.getHsts();
        SecurityHeadersProperties.OtherHeadersConfig other = properties.getOther();

        if (csp.isEnable()) {
            String cspHeaderValue = buildCspHeaderValue(csp);
            String cspHeaderName = "report-only".equalsIgnoreCase(csp.getMode())
                    ? "Content-Security-Policy-Report-Only"
                    : "Content-Security-Policy";
            response.setHeader(cspHeaderName, cspHeaderValue);
        }

        if (hsts.isEnable() && isHttpsRequest(request)) {
            StringBuilder hstsValue = new StringBuilder();
            hstsValue.append("max-age=").append(hsts.getMaxAge());
            if (hsts.isIncludeSubDomains()) {
                hstsValue.append("; includeSubDomains");
            }
            if (hsts.isPreload()) {
                hstsValue.append("; preload");
            }
            response.setHeader("Strict-Transport-Security", hstsValue.toString());
        }

        if (other.getXFrameOptions() != null && !other.getXFrameOptions().isEmpty()) {
            response.setHeader("X-Frame-Options", other.getXFrameOptions());
        }

        if (other.getXContentTypeOptions() != null && !other.getXContentTypeOptions().isEmpty()) {
            response.setHeader("X-Content-Type-Options", other.getXContentTypeOptions());
        }

        if (other.getXXssProtection() != null && !other.getXXssProtection().isEmpty()) {
            response.setHeader("X-XSS-Protection", other.getXXssProtection());
        }

        if (other.getReferrerPolicy() != null && !other.getReferrerPolicy().isEmpty()) {
            response.setHeader("Referrer-Policy", other.getReferrerPolicy());
        }

        if (other.getCrossOriginOpenerPolicy() != null && !other.getCrossOriginOpenerPolicy().isEmpty()) {
            response.setHeader("Cross-Origin-Opener-Policy", other.getCrossOriginOpenerPolicy());
        }

        if (other.getCrossOriginEmbedderPolicy() != null && !other.getCrossOriginEmbedderPolicy().isEmpty()) {
            response.setHeader("Cross-Origin-Embedder-Policy", other.getCrossOriginEmbedderPolicy());
        }

        if (other.getCrossOriginResourcePolicy() != null && !other.getCrossOriginResourcePolicy().isEmpty()) {
            response.setHeader("Cross-Origin-Resource-Policy", other.getCrossOriginResourcePolicy());
        }

        if (other.getPermissionsPolicy() != null && !other.getPermissionsPolicy().isEmpty()) {
            response.setHeader("Permissions-Policy", other.getPermissionsPolicy());
        }
    }

    private String buildCspHeaderValue(SecurityHeadersProperties.CspConfig csp) {
        StringBuilder sb = new StringBuilder();

        if (csp.getDefaultSrc() != null && !csp.getDefaultSrc().isEmpty()) {
            sb.append("default-src ").append(csp.getDefaultSrc()).append("; ");
        }
        if (csp.getScriptSrc() != null && !csp.getScriptSrc().isEmpty()) {
            sb.append("script-src ").append(csp.getScriptSrc()).append("; ");
        }
        if (csp.getStyleSrc() != null && !csp.getStyleSrc().isEmpty()) {
            sb.append("style-src ").append(csp.getStyleSrc()).append("; ");
        }
        if (csp.getImgSrc() != null && !csp.getImgSrc().isEmpty()) {
            sb.append("img-src ").append(csp.getImgSrc()).append("; ");
        }
        if (csp.getFontSrc() != null && !csp.getFontSrc().isEmpty()) {
            sb.append("font-src ").append(csp.getFontSrc()).append("; ");
        }
        if (csp.getConnectSrc() != null && !csp.getConnectSrc().isEmpty()) {
            sb.append("connect-src ").append(csp.getConnectSrc()).append("; ");
        }
        if (csp.getFrameAncestors() != null && !csp.getFrameAncestors().isEmpty()) {
            sb.append("frame-ancestors ").append(csp.getFrameAncestors()).append("; ");
        }
        if (csp.getObjectSrc() != null && !csp.getObjectSrc().isEmpty()) {
            sb.append("object-src ").append(csp.getObjectSrc()).append("; ");
        }
        if (csp.getBaseUri() != null && !csp.getBaseUri().isEmpty()) {
            sb.append("base-uri ").append(csp.getBaseUri()).append("; ");
        }
        if (csp.getFormAction() != null && !csp.getFormAction().isEmpty()) {
            sb.append("form-action ").append(csp.getFormAction()).append("; ");
        }
        if (csp.getRequireTrustedTypesFor() != null && !csp.getRequireTrustedTypesFor().isEmpty()) {
            sb.append("require-trusted-types-for '").append(csp.getRequireTrustedTypesFor()).append("'; ");
        }
        if (csp.getCustomDirectives() != null && !csp.getCustomDirectives().isEmpty()) {
            sb.append(csp.getCustomDirectives());
        }

        return sb.toString().trim();
    }

    private boolean isHttpsRequest(HttpServletRequest request) {
        String scheme = "https";
        return request.isSecure()
                || scheme.equalsIgnoreCase(request.getScheme())
                || scheme.equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"))
                || scheme.equalsIgnoreCase(request.getHeader("X-Forwarded-Scheme"));
    }
}
