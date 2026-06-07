package cn.jinynet.starter.web.resolver;


import cn.jinynet.starter.crypto.handler.CryptHandler;
import cn.jinynet.starter.web.annotation.CryptArg;
import cn.jinynet.starter.common.helper.SpringHelper;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Objects;

/**
 * 密文参数解析器
 *
 * @author jinty
 * @since 1.0.0
 */
@Slf4j
public class CryptArgResolver implements HandlerMethodArgumentResolver {

    public CryptArgResolver() {
    }

    @Override
    public boolean supportsParameter(@NonNull MethodParameter parameter) {
        CryptArg cryptArg = parameter.getParameterAnnotation(CryptArg.class);
        return cryptArg != null;
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        // 从请求中解析参数值
        String parameterValue = webRequest.getParameter(Objects.requireNonNull(parameter.getParameterName()));
        if (parameterValue == null) {
            return null;
        }
        // 获取注解
        CryptArg cryptArg = parameter.getParameterAnnotation(CryptArg.class);
        if (cryptArg == null) {
            return parameterValue;
        }
        // 获取处理器
        Class<? extends CryptHandler> handlerClass = cryptArg.handler();
        CryptHandler cryptHandler = SpringHelper.getBean(handlerClass);
//        if (cryptHandler == null) {
//            log.warn("未找到对应的加解密处理器：{}", handlerClass);
//            return parameterValue;
//        }
        // 解密
        Class<?> parameterType = parameter.getParameterType();
        return cryptHandler.decode(parameterValue, parameterType);
    }
}
