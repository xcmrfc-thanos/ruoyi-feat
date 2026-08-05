package com.ruoyi.framework.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.ruoyi.framework.holder.FeatContextHolder;
import com.ruoyi.framework.satoken.SaStorageForFeat;
import tech.smartboot.feat.router.Chain;
import tech.smartboot.feat.router.Context;
import tech.smartboot.feat.router.Interceptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * 路由级登录拦截器（位于 {@link GlobalExceptionInterceptor} 内层）。
 * <p>
 * 每个请求：set FeatContextHolder -&gt; 白名单跳过 -&gt; 否则 {@code StpUtil.checkLogin()} -&gt;
 * chain.proceed() -&gt; finally 清理 FeatContextHolder 与 SaStorage。
 * <p>
 * FeatContextHolder 必须在 checkLogin 之前设置，因为 Sa-Token 适配器经它读取当前请求。
 */
public class LoginRouterInterceptor implements Interceptor {

    private static final Set<String> WHITELIST = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "/login", "/captchaImage", "/register", "/", "/index.html"
    )));

    private static final Set<String> STATIC_SUFFIXES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            ".js", ".css", ".html", ".htm", ".map", ".json",
            ".png", ".jpg", ".jpeg", ".gif", ".ico", ".svg", ".woff", ".woff2", ".ttf", ".eot"
    )));

    @Override
    public void intercept(Context context, CompletableFuture<Void> completableFuture, Chain chain) throws Throwable {
        FeatContextHolder.set(context);
        try {
            if (!isWhitelisted(context.Request.getRequestURI())) {
                StpUtil.checkLogin();
            }
            chain.proceed(context, completableFuture);
        } finally {
            FeatContextHolder.clear();
            SaStorageForFeat.clear();
        }
    }

    private boolean isWhitelisted(String uri) {
        if (uri == null) {
            return false;
        }
        if (WHITELIST.contains(uri) || uri.startsWith("/static/")) {
            return true;
        }
        for (String suffix : STATIC_SUFFIXES) {
            if (uri.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }
}
