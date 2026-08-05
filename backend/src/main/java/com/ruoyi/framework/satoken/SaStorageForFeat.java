package com.ruoyi.framework.satoken;

import cn.dev33.satoken.context.model.SaStorage;
import tech.smartboot.feat.core.server.HttpRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Sa-Token 请求级存储适配器。
 * <p>
 * Sa-Token 在单次请求内会多次调用 {@code SaTokenContext.getStorage()}（如缓存解析到的
 * token 值），因此必须返回同一实例。这里用 ThreadLocal 按请求缓存实例，由
 * {@code LoginRouterInterceptor} 在请求结束时调用 {@link #clear()} 释放。
 * <p>
 * 说明（SPIKE 9.2）：任务规格描述“从 header Authorization/Bearer 读写 token”。
 * 实际 sa-token 1.39 中 token 的读取/写出由 {@link SaRequestForFeat#getHeader} 与
 * {@link SaResponseForFeat#setHeader} 承担（配置 token-name=Authorization、token-prefix=Bearer），
 * SaStorage 仅作请求内属性缓存。本类实现标准 SaStorage 语义（基于内存 Map）。
 */
public class SaStorageForFeat implements SaStorage {

    private static final ThreadLocal<SaStorageForFeat> CURRENT = new ThreadLocal<>();

    private final HttpRequest request;
    private final Map<String, Object> attributes = new HashMap<>();

    SaStorageForFeat(HttpRequest request) {
        this.request = request;
    }

    /**
     * 取当前请求绑定的存储实例；同一请求复用同一实例。
     */
    public static SaStorageForFeat current(HttpRequest request) {
        SaStorageForFeat storage = CURRENT.get();
        if (storage == null || storage.request != request) {
            storage = new SaStorageForFeat(request);
            CURRENT.set(storage);
        }
        return storage;
    }

    /**
     * 请求结束清理（由 LoginRouterInterceptor 的 finally 调用）。
     */
    public static void clear() {
        CURRENT.remove();
    }

    @Override
    public Object getSource() {
        return request;
    }

    @Override
    public SaStorageForFeat set(String key, Object value) {
        attributes.put(key, value);
        return this;
    }

    @Override
    public Object get(String key) {
        return attributes.get(key);
    }

    @Override
    public SaStorageForFeat delete(String key) {
        attributes.remove(key);
        return this;
    }
}
