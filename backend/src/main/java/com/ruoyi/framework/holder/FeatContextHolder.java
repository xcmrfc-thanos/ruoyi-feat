package com.ruoyi.framework.holder;

import tech.smartboot.feat.router.Context;

/**
 * 请求上下文 ThreadLocal 持有器。
 * <p>
 * Feat 的路由级拦截器 {@code tech.smartboot.feat.router.Interceptor} 在请求入口把
 * {@link Context} 存入本 ThreadLocal，请求结束清理。Sa-Token 适配器及其它需要访问
 * 当前请求的组件经 {@link #current()} 取回 Context。
 * <p>
 * 跨流契约（S2/S5/S6 消费）：{@code FeatContextHolder.current()} 返回当前请求的
 * {@code tech.smartboot.feat.router.Context}。
 */
public final class FeatContextHolder {

    private static final ThreadLocal<Context> CONTEXT_HOLDER = new ThreadLocal<>();

    private FeatContextHolder() {
    }

    public static void set(Context context) {
        CONTEXT_HOLDER.set(context);
    }

    public static Context current() {
        return CONTEXT_HOLDER.get();
    }

    public static void clear() {
        CONTEXT_HOLDER.remove();
    }
}
