package com.ruoyi.framework.web.service;

import java.util.concurrent.TimeUnit;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.Value;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.user.UserPasswordNotMatchException;
import com.ruoyi.common.exception.user.UserPasswordRetryLimitExceedException;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * 登录密码方法（Sa-Token 版，去除 Spring Security AuthenticationContextHolder）。
 *
 * @author ruoyi
 */
@Bean("passwordService")
public class SysPasswordService
{
    @Autowired
    private RedisCache redisCache;

    @Value("${user.password.maxRetryCount:5}")
    private int maxRetryCount;

    @Value("${user.password.lockTime:10}")
    private int lockTime;

    public void setMaxRetryCount(int maxRetryCount) {
        this.maxRetryCount = maxRetryCount;
    }

    public void setLockTime(int lockTime) {
        this.lockTime = lockTime;
    }

    /**
     * 登录账户密码错误次数缓存键名
     */
    private String getCacheKey(String username)
    {
        return CacheConstants.PWD_ERR_CNT_KEY + username;
    }

    /**
     * 校验登录密码与错误锁定。
     *
     * @param user        用户
     * @param username    登录账户名（用于错误计数缓存键）
     * @param rawPassword 明文密码
     */
    public void validate(SysUser user, String username, String rawPassword)
    {
        Integer retryCount = redisCache.getCacheObject(getCacheKey(username));
        if (retryCount == null)
        {
            retryCount = 0;
        }
        if (retryCount >= maxRetryCount)
        {
            throw new UserPasswordRetryLimitExceedException(maxRetryCount, lockTime);
        }
        if (!matches(user, rawPassword))
        {
            retryCount = retryCount + 1;
            redisCache.setCacheObject(getCacheKey(username), retryCount, lockTime, TimeUnit.MINUTES);
            throw new UserPasswordNotMatchException();
        }
        else
        {
            clearLoginRecordCache(username);
        }
    }

    public boolean matches(SysUser user, String rawPassword)
    {
        return SecurityUtils.matchesPassword(rawPassword, user.getPassword());
    }

    public void clearLoginRecordCache(String loginName)
    {
        if (redisCache.hasKey(getCacheKey(loginName)))
        {
            redisCache.deleteObject(getCacheKey(loginName));
        }
    }
}
