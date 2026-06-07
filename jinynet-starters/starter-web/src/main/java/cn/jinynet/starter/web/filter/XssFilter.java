package cn.jinynet.starter.web.filter;


import cn.jinynet.starter.web.types.properties.XssProperties;
import cn.jinynet.starter.web.utils.PathMatcherUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

/**
 * XSS防护过滤器，基于配置文件参数进行过滤
 */
public class XssFilter extends OncePerRequestFilter {

    private final XssProperties xssProperties;

    public XssFilter(XssProperties xssProperties) {
        this.xssProperties = xssProperties;
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,@NotNull  HttpServletResponse response,
                                    @NotNull  FilterChain chain) throws ServletException, IOException {
        // 如果XSS防护未启用，直接放行
        if (!xssProperties.isEnable()) {
            chain.doFilter(request, response);
            return;
        }

        // 检查是否为排除路径
        if (PathMatcherUtil.isExcluded(request, xssProperties.getExcludePaths())) {
            chain.doFilter(request, response);
            return;
        }

        // 使用XSS请求包装器处理请求
        ContentCachingRequestWrapper cachingRequest = new ContentCachingRequestWrapper(request, 1024*1024);
        XssRequestWrapper xssRequest = new XssRequestWrapper(cachingRequest);
        chain.doFilter(xssRequest, response);
    }
}
