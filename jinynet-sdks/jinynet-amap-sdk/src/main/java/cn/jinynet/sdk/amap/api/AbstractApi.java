package cn.jinynet.sdk.amap.api;

import cn.jinynet.sdk.amap.client.AMapHttpExecutor;

/**
 * 抽象高德开放Api
 *
 * @author jinty
 * @since 1.0
 */
public abstract class AbstractApi {
    protected AMapHttpExecutor http;

    public AbstractApi(AMapHttpExecutor http) {
        this.http = http;
    }
}