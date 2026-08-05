package com.ruoyi.framework.interceptor;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.DemoModeException;
import tech.smartboot.feat.core.server.HttpResponse;
import tech.smartboot.feat.router.Chain;
import tech.smartboot.feat.router.Context;
import tech.smartboot.feat.router.Interceptor;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * 路由级全局异常拦截器（最外层）。
 * <p>
 * 捕获整条调用链抛出的 Throwable，映射为统一 {@link AjaxResult} JSON 写回响应：
 * <ul>
 *   <li>{@link NotLoginException} -&gt; 401</li>
 *   <li>{@link NotPermissionException} / {@link NotRoleException} -&gt; 403</li>
 *   <li>{@link ServiceException} -&gt; 其 code（缺省 500）</li>
 *   <li>其它 -&gt; 500 兜底</li>
 * </ul>
 * 必须先于 {@link LoginRouterInterceptor} 注册，以包住登录校验与控制器异常。
 */
public class GlobalExceptionInterceptor implements Interceptor {

    @Override
    public void intercept(Context context, CompletableFuture<Void> completableFuture, Chain chain) throws Throwable {
        try {
            chain.proceed(context, completableFuture);
        } catch (Throwable e) {
            writeError(context, e);
            if (!completableFuture.isDone()) {
                completableFuture.complete(null);
            }
        }
    }

    private void writeError(Context context, Throwable e) {
        int code;
        String msg;
        if (e instanceof NotLoginException) {
            code = HttpStatus.UNAUTHORIZED;
            msg = "未登录，或登录状态已过期";
        } else if (e instanceof NotPermissionException || e instanceof NotRoleException) {
            code = HttpStatus.FORBIDDEN;
            msg = "没有权限，请联系管理员授权";
        } else if (e instanceof ServiceException) {
            Integer sc = ((ServiceException) e).getCode();
            code = sc != null ? sc : HttpStatus.ERROR;
            msg = ((ServiceException) e).getMessage();
        } else if (e instanceof DemoModeException) {
            code = HttpStatus.FORBIDDEN;
            msg = "演示模式下不允许执行写操作";
        } else {
            code = HttpStatus.ERROR;
            msg = e.getMessage() != null ? e.getMessage() : "系统异常";
        }
        if (msg == null || msg.isEmpty()) {
            msg = "操作失败";
        }
        AjaxResult ajax = AjaxResult.error(code, msg);
        byte[] bytes = JSON.toJSONBytes(ajax);
        HttpResponse response = context.Response;
        response.setContentType("application/json;charset=utf-8");
        response.setContentLength(bytes.length);
        try {
            response.write(bytes);
        } catch (IOException ignored) {
        }
    }
}
