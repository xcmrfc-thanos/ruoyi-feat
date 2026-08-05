package com.ruoyi.framework.interceptor;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.holder.FeatContextHolder;
import com.ruoyi.system.domain.SysOperLog;
import com.ruoyi.system.service.ISysOperLogService;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;
import tech.smartboot.feat.core.server.HttpRequest;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 按 {@link Log} 记录控制器操作日志。
 *
 * <p>日志写入失败只记录到标准错误，不覆盖原业务结果或异常。</p>
 */
@Interceptor
public class LogInterceptor {

    private static final String UNKNOWN = "unknown";

    @Autowired
    private ISysOperLogService operLogService;

    @AroundInvoke
    public Object record(InvocationContext context) throws Exception {
        Method method = context.getMethod();
        Log annotation = method.getAnnotation(Log.class);
        if (annotation == null) {
            return context.proceed();
        }

        long start = System.currentTimeMillis();
        SysOperLog operLog = createLog(method, annotation, context.getParameters());
        try {
            Object result = context.proceed();
            operLog.setStatus(HttpStatus.SUCCESS);
            if (annotation.isSaveResponseData()) {
                operLog.setJsonResult(toJson(result));
            }
            return result;
        } catch (Exception ex) {
            operLog.setStatus(HttpStatus.ERROR);
            operLog.setErrorMsg(messageOf(ex));
            throw ex;
        } finally {
            operLog.setCostTime(System.currentTimeMillis() - start);
            persist(operLog);
        }
    }

    private SysOperLog createLog(Method method, Log annotation, Object[] parameters) {
        SysOperLog operLog = new SysOperLog();
        operLog.setTitle(annotation.title());
        operLog.setBusinessType(businessType(annotation.businessType()));
        operLog.setOperatorType(annotation.operatorType().ordinal());
        operLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());

        HttpRequest request = currentRequest();
        if (request != null) {
            operLog.setRequestMethod(request.getMethod());
            operLog.setOperUrl(request.getRequestURI());
            operLog.setOperIp(IpUtils.getIpAddr(request));
        } else {
            operLog.setOperUrl(UNKNOWN);
            operLog.setOperIp(UNKNOWN);
        }
        operLog.setOperName(currentUsername());
        operLog.setOperTime(new java.util.Date());
        if (annotation.isSaveRequestData()) {
            operLog.setOperParam(toJson(parameters, method, annotation.excludeParamNames()));
        }
        return operLog;
    }

    private String toJson(Object[] parameters, Method method, String[] excludedNames) {
        Set<String> excluded = Stream.of(excludedNames).collect(Collectors.toSet());
        Map<String, Object> values = new LinkedHashMap<>();
        java.lang.reflect.Parameter[] methodParameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            String name = i < methodParameters.length ? methodParameters[i].getName() : "arg" + i;
            if (!excluded.contains(name)) {
                values.put(name, parameters[i]);
            }
        }
        return toJson(values);
    }

    private String toJson(Object value) {
        try {
            return JSON.toJSONString(value);
        } catch (Exception ex) {
            return "[unserializable: " + messageOf(ex) + "]";
        }
    }

    private void persist(SysOperLog operLog) {
        try {
            operLogService.insertOperlog(operLog);
        } catch (Throwable ex) {
            System.err.println("操作日志写入失败: " + messageOf(ex));
        }
    }

    private HttpRequest currentRequest() {
        return FeatContextHolder.current() == null ? null : FeatContextHolder.current().Request;
    }

    private String currentUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (RuntimeException ex) {
            return UNKNOWN;
        }
    }

    private int businessType(BusinessType type) {
        return type.ordinal();
    }

    private String messageOf(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null || message.isEmpty() ? throwable.getClass().getSimpleName() : message;
    }
}
