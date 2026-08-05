package com.ruoyi.framework.interceptor;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.holder.FeatContextHolder;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;
import tech.smartboot.feat.core.server.HttpRequest;

import java.util.concurrent.TimeUnit;

/** 基于请求指纹的短时间防重复提交拦截器。 */
@Interceptor
public class RepeatSubmitInterceptor {

    @Autowired
    private RedisCache redisCache;

    @AroundInvoke
    public Object prevent(InvocationContext context) throws Exception {
        RepeatSubmit annotation = context.getMethod().getAnnotation(RepeatSubmit.class);
        if (annotation == null) {
            return context.proceed();
        }
        String key = CacheConstants.REPEAT_SUBMIT_KEY + fingerprint(context);
        if (redisCache.hasKey(key)) {
            throw new ServiceException(annotation.message(), HttpStatus.CONFLICT);
        }
        redisCache.setCacheObject(key, Boolean.TRUE, annotation.interval(), TimeUnit.MILLISECONDS);
        return context.proceed();
    }

    private String fingerprint(InvocationContext context) {
        HttpRequest request = FeatContextHolder.current() == null ? null : FeatContextHolder.current().Request;
        String requestPart = request == null ? "" : request.getMethod() + ":" + request.getRequestURI();
        return requestPart + ":" + context.getMethod().toGenericString() + ":" + JSON.toJSONString(context.getParameters());
    }
}
