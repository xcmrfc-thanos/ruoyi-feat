package com.ruoyi;

import com.ruoyi.framework.interceptor.GlobalExceptionInterceptor;
import com.ruoyi.framework.interceptor.LoginRouterInterceptor;
import com.ruoyi.framework.interceptor.DemoModeInterceptor;
import tech.smartboot.feat.cloud.FeatCloud;
import tech.smartboot.feat.router.Router;

/**
 * RuoYi-Feat 启动入口。
 * <p>
 * FeatCloud 启动后在 Router 上注册路由级拦截器：
 * 先 {@link GlobalExceptionInterceptor}（最外层，统一异常映射），再 {@link LoginRouterInterceptor}
 * （内层，set/clear FeatContextHolder + 登录校验）。注册顺序即执行顺序。
 * 方法级拦截器（Permission/Validation/Transactional）由 AOT 经 @Interceptors 织入，无需在此注册。
 */
public class RuoYiApplication {

    public static void main(String[] args) {
        FeatCloud.cloudServer(opts -> {
            Router router = opts.getRouter();
            router.addInterceptor("/*", new GlobalExceptionInterceptor());
            router.addInterceptor("/*", new LoginRouterInterceptor());
            router.addInterceptor("/*", new DemoModeInterceptor());
        }).listen();
    }
}
