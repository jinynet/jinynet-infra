package cn.jinynet.starter.web.filter;


import cn.jinynet.starter.web.types.properties.CsrfProperties;
import cn.jinynet.starter.web.utils.PathMatcherUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.catalina.filters.CsrfPreventionFilter;

import java.io.IOException;

/**
 * CSRF防护过滤器，基于配置文件参数进行过滤
 */
public class CsrfFilter extends CsrfPreventionFilter {

    private final CsrfProperties csrfProperties;

    public CsrfFilter(CsrfProperties csrfProperties) {
        this.csrfProperties = csrfProperties;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        // 如果CSRF防护未启用，直接放行
        if (!csrfProperties.isEnable()) {
            chain.doFilter(request, response);
            return;
        }

        // 检查是否为排除路径
        if (PathMatcherUtil.isExcluded(httpRequest, csrfProperties.getExcludePaths())) {
            chain.doFilter(request, response);
            return;
        }
        super.doFilter(request, response, chain);
    }

}