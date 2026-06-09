package cn.jinynet.starter.sensitive.core;

import cn.jinynet.starter.sensitive.spi.SensitiveHandler;
import cn.jinynet.starter.sensitive.types.SensitiveTypeEnum;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 敏感数据处理工厂
 *
 * @author jinty
 * @since 1.0
 */
public class SensitiveHandlerFactory {

    private final Map<SensitiveTypeEnum, SensitiveHandler> handlerMap;
    private final Map<String, SensitiveHandler> customHandlerMap = new ConcurrentHashMap<>();

    public SensitiveHandlerFactory(Map<SensitiveTypeEnum, SensitiveHandler> handlerMap) {
        this.handlerMap = new HashMap<>(handlerMap);
    }

    public SensitiveHandler getHandler(SensitiveTypeEnum type) {
        // 先查找内置处理器
        SensitiveHandler handler = handlerMap.get(type);
        if (handler != null) {
            return handler;
        }

        // 再查找自定义处理器
        return customHandlerMap.values().stream()
                .filter(h -> h.supports(type))
                .findFirst()
                .orElse(null);
    }

    /**
     * 注册自定义处理器
     *
     * @param handler 自定义处理器
     */
    public void registerCustomHandler(SensitiveHandler handler) {
        if (handler != null) {
            customHandlerMap.put(handler.getClass().getName(), handler);
        }
    }

    /**
     * 批量注册自定义处理器
     *
     * @param handlers 处理器列表
     */
    public void registerCustomHandlers(java.util.List<SensitiveHandler> handlers) {
        if (handlers != null) {
            handlers.forEach(this::registerCustomHandler);
        }
    }
}
