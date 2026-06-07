package cn.jinynet.demo.gateway.config;

import com.alibaba.csp.sentinel.adapter.spring.webflux.callback.BlockRequestHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * 网关限流配置
 *
 * @author jinty
 * @since 1.0
 */

@Configuration
public class SentinelGatewayConfig {

    public SentinelGatewayConfig() {
        initBlockHandler();
    }

    private void initBlockHandler() {
        BlockRequestHandler blockRequestHandler = (exchange, t) -> {
            String message = "请求被限流或熔断";

            if (t != null) {
                String exceptionName = t.getClass().getSimpleName();
                if ("FlowException".equals(exceptionName)) {
                    message = "访问频率过高，请稍后重试";
                } else if ("DegradeException".equals(exceptionName)) {
                    message = "服务暂时不可用，请稍后重试";
                } else if ("ParamFlowException".equals(exceptionName)) {
                    message = "参数限流，请调整请求参数";
                } else if ("SystemBlockException".equals(exceptionName)) {
                    message = "系统负载过高，请稍后重试";
                }
            }

            return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(BodyInserters.fromValue(
                            "{\"code\":429,\"message\":\"" + message + "\"}"
                    ));
        };

//        GatewayCallbackManager.setBlockHandler(blockRequestHandler);
    }
}