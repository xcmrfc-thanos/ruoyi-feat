package com.ruoyi.framework.interceptor;

import com.ruoyi.common.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Set;

/**
 * 方法级参数校验拦截器。
 * <p>
 * SPIKE 9.1 PASS：Feat AOT（ControllerSerializer）将 JSON 请求体经
 * {@code getParams(ctx.Request).to(PojoType.class)} 绑定为 POJO 并作为实参传入方法，
 * 故拦截器经 {@link InvocationContext#getParameters()} 可拿到已绑定对象。
 * <p>
 * 本拦截器扫描带 {@link Valid} 的参数，调用 {@link Validator#validate} 校验，
 * 首个违规即抛 {@link ServiceException}（由 GlobalExceptionInterceptor 映射 500/其 code）。
 * 用法：{@code @Interceptors(ValidationInterceptor.class) + @Valid SysUser user}（S6 织入）。
 */
@Interceptor
public class ValidationInterceptor {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @AroundInvoke
    public Object validate(InvocationContext context) throws Exception {
        Method method = context.getMethod();
        Object[] args = context.getParameters();
        Parameter[] parameters = method.getParameters();
        Annotation[][] paramAnnotations = method.getParameterAnnotations();
        int limit = Math.min(Math.min(parameters.length, args.length), paramAnnotations.length);
        for (int i = 0; i < limit; i++) {
            Object arg = args[i];
            if (arg == null) {
                continue;
            }
            boolean hasValid = false;
            for (Annotation a : paramAnnotations[i]) {
                if (a instanceof Valid) {
                    hasValid = true;
                    break;
                }
            }
            if (!hasValid) {
                continue;
            }
            Set<ConstraintViolation<Object>> violations = VALIDATOR.validate(arg);
            if (!violations.isEmpty()) {
                ConstraintViolation<Object> first = violations.iterator().next();
                throw new ServiceException(first.getMessage());
            }
        }
        return context.proceed();
    }
}
