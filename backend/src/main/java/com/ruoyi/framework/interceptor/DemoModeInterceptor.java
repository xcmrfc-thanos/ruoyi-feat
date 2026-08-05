package com.ruoyi.framework.interceptor;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.DemoModeException;
import tech.smartboot.feat.core.server.HttpRequest;
import tech.smartboot.feat.router.Chain;
import tech.smartboot.feat.router.Context;
import tech.smartboot.feat.router.Interceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** 演示模式下阻断业务写请求，保留认证和验证码入口。 */
public class DemoModeInterceptor implements Interceptor {

    private static final Set<String> PUBLIC_WRITE_PATHS = new HashSet<>(Arrays.asList(
            "/login", "/register", "/logout", "/captchaImage"));

    @Override
    public void intercept(Context context, CompletableFuture<Void> future, Chain chain) throws Throwable {
        HttpRequest request = context.Request;
        if (RuoYiConfig.isDemoEnabled() && isWrite(request) && !PUBLIC_WRITE_PATHS.contains(request.getRequestURI())) {
            throw new DemoModeException();
        }
        chain.proceed(context, future);
    }

    private boolean isWrite(HttpRequest request) {
        String method = request.getMethod();
        return "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method);
    }
}
