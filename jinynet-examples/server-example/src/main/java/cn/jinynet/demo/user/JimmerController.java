package cn.jinynet.demo.user;

import cn.jinynet.starter.common.types.result.Result;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Jimmer ORM测试
 *
 * @author jinty
 * @since 1.0
 */
@RestController
@RequestMapping("/jimmer")
@RequiredArgsConstructor
public class JimmerController {

    /**
     * 测试内部类参数生成的接口文档
     *
     * @param request 请求参数
     * @return 响应参数
     */
    @GetMapping
    public Result<Response> test(Request request) {
        return Result.success(new Response(request.name));
    }


    /**
     * 请求参数
     */
    @Data
    public static class Request {
        /**
         * 姓名
         */
        private String name;
    }

    /**
     * 响应参数
     */
    @Data
    public static class Response {
        /**
         * 长度
         */
        private Integer length;

        public Response(String name) {
            this.length = name.length();
        }
    }
}
