package com.ruoyi.framework.interceptor;

import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.holder.FeatContextHolder;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;
import tech.smartboot.feat.core.server.HttpRequest;

import java.util.concurrent.TimeUnit;

/** 基于缓存计数的声明式限流拦截器。 */
@Interceptor
public class RateLimiterInterceptor {

    @Autowired
    private RedisCache redisCache;

    @AroundInvoke
    public Object limit(InvocationContext context) throws Exception {
        RateLimiter annotation = context.getMethod().getAnnotation(RateLimiter.class);
        if (annotation == null) {
            return context.proceed();
        }
        String key = annotation.key() + context.getMethod().toGenericString();
        if (annotation.limitType() == LimitType.IP) {
            key += ":" + clientIp();
        }
        Integer count = redisCache.getCacheObject(key);
        int current = count == null ? 0 : count;
        if (current >= annotation.count()) {
            throw new ServiceException("请求过于频繁，请稍候再试", HttpStatus.TOO_MANY_REQUESTS);
        }
        redisCache.setCacheObject(key, current + 1, annotation.time(), TimeUnit.SECONDS);
        return context.proceed();
    }

    private String clientIp() {
        HttpRequest request = FeatContextHolder.current() == null ? null : FeatContextHolder.current().Request;
        return IpUtils.getIpAddr(request);
    }
}
