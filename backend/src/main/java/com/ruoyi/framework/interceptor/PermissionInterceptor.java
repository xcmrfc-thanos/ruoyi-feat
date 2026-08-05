package com.ruoyi.framework.interceptor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;

import java.lang.reflect.Method;

/**
 * 方法级权限拦截器。
 * <p>
 * 从 {@link InvocationContext#getMethod()} 读取 Sa-Token 的 {@link SaCheckPermission} /
 * {@link SaCheckRole}（RUNTIME 注解，反射可读），调用 {@code StpUtil.checkPermission/checkRole}
 * 校验，缺权抛 NotPermissionException/NotRoleException（由 GlobalExceptionInterceptor 映射 403），
 * 再 {@code proceed()}。
 * <p>
 * 用法：Controller 方法以 {@code @Interceptors(PermissionInterceptor.class) +
 * @SaCheckPermission("system:user:list")} 组合声明（S6 适配时织入）。
 * <p>
 * 注：logical 取默认 AND 语义（逐项校验）；OR 语义需 S6 用 hasAny* 注解或扩展本类读取 logical。
 */
@Interceptor
public class PermissionInterceptor {

    @AroundInvoke
    public Object check(InvocationContext context) throws Exception {
        Method method = context.getMethod();
        SaCheckPermission permission = method.getAnnotation(SaCheckPermission.class);
        if (permission != null) {
            for (String p : permission.value()) {
                if (p != null && !p.isEmpty()) {
                    StpUtil.checkPermission(p);
                }
            }
        }
        SaCheckRole role = method.getAnnotation(SaCheckRole.class);
        if (role != null) {
            for (String r : role.value()) {
                if (r != null && !r.isEmpty()) {
                    StpUtil.checkRole(r);
                }
            }
        }
        return context.proceed();
    }
}
