package cn.jinynet.demo.auth.config;

import com.alibaba.csp.sentinel.adapter.spring.webmvc_v6x.callback.BlockExceptionHandler;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

/**
 * Sentinel异常处理
 *
 * @author jinty
 * @since 1.0
 */

@Component
public class SentinelBlockExceptionHandler implements BlockExceptionHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, String resourceName, BlockException e) throws Exception {
        response.setStatus(429);
        response.setContentType("application/json;charset=UTF-8");

        String message = "请求被限流或熔断";
        String exceptionName = e.getClass().getSimpleName();

        if ("FlowException".equals(exceptionName)) {
            message = "访问频率过高，请稍后重试";
        } else if ("DegradeException".equals(exceptionName)) {
            message = "服务暂时不可用，请稍后重试";
        } else if ("ParamFlowException".equals(exceptionName)) {
            message = "参数限流，请调整请求参数";
        } else if ("SystemBlockException".equals(exceptionName)) {
            message = "系统负载过高，请稍后重试";
        }

        response.getWriter().write(
                "{\"code\":429,\"message\":\"" + message + "\"}"
        );
    }
}
