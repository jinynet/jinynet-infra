package cn.jinynet.starter.web.filter;

import cn.jinynet.starter.web.types.properties.CorsProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * CORS跨域过滤器
 * <p>
 * 基于配置文件参数对请求进行过滤
 * </p>
 *
 * @author jinty
 * @see org.springframework.web.filter.CorsFilter
 */
public class CorsFilter extends OncePerRequestFilter {

    private final CorsProperties corsProperties;

    public CorsFilter(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain chain) throws ServletException, IOException {
        // 如果CORS未启用，直接放行
        if (!corsProperties.isEnable()) {
            chain.doFilter(request, response);
            return;
        }

        // 设置允许的源
        List<String> allowedOrigins = corsProperties.getAllowedOrigins();
        String origin = request.getHeader("Origin");
        if (origin != null && !allowedOrigins.isEmpty()) {
            if (allowedOrigins.contains("*")) {
                response.setHeader("Access-Control-Allow-Origin", origin);
            } else if (allowedOrigins.contains(origin)) {
                response.setHeader("Access-Control-Allow-Origin", origin);
            }
        }

        // 设置允许的凭证
        if (corsProperties.isAllowCredentials()) {
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }

        // 设置允许的方法
        String allowedMethods = String.join(",", corsProperties.getAllowedMethods());
        response.setHeader("Access-Control-Allow-Methods", allowedMethods);

        // 设置允许的请求头
        String allowedHeaders = String.join(",", corsProperties.getAllowedHeaders());
        response.setHeader("Access-Control-Allow-Headers", allowedHeaders);

        // 设置暴露的响应头
        if (!corsProperties.getExposedHeaders().isEmpty()) {
            String exposedHeaders = String.join(",", corsProperties.getExposedHeaders());
            response.setHeader("Access-Control-Expose-Headers", exposedHeaders);
        }

        // 设置预检请求的缓存时间
        response.setHeader("Access-Control-Max-Age", String.valueOf(corsProperties.getMaxAge()));

        // 处理预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        chain.doFilter(request, response);
    }
}
