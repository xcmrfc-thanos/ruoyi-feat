package com.ruoyi.web.controller.monitor;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.cloud.annotation.PathParam;
import tech.smartboot.feat.cloud.annotation.Autowired;
import cn.dev33.satoken.annotation.SaCheckPermission;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysCache;

/**
 * 缓存监控
 *
 * @author ruoyi
 */
@Controller("/monitor/cache")
public class CacheController
{
    @Autowired
    private RedisCache redisCache;

    private final static List<SysCache> caches = new ArrayList<SysCache>();
    {
        caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
        caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, "配置信息"));
        caches.add(new SysCache(CacheConstants.SYS_DICT_KEY, "数据字典"));
        caches.add(new SysCache(CacheConstants.CAPTCHA_CODE_KEY, "验证码"));
        caches.add(new SysCache(CacheConstants.REPEAT_SUBMIT_KEY, "防重提交"));
        caches.add(new SysCache(CacheConstants.RATE_LIMIT_KEY, "限流处理"));
        caches.add(new SysCache(CacheConstants.PWD_ERR_CNT_KEY, "密码错误次数"));
    }

    @SuppressWarnings("deprecation")
    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(method = RequestMethod.GET)
    public AjaxResult getInfo() throws Exception
    {
        // RedisCache 为进程内实现（Phase2 替换为 Redisun 后可返回真实 INFO/commandStats）
        Properties info = new Properties();
        Collection<String> allKeys = redisCache.keys("*");
        Object dbSize = allKeys == null ? 0 : allKeys.size();

        Map<String, Object> result = new HashMap<>(3);
        result.put("info", info);
        result.put("dbSize", dbSize);

        List<Map<String, String>> pieList = new ArrayList<>();
        result.put("commandStats", pieList);
        return AjaxResult.success(result);
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/getNames", method = RequestMethod.GET)
    public AjaxResult cache()
    {
        return AjaxResult.success(caches);
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/getKeys/{cacheName}", method = RequestMethod.GET)
    public AjaxResult getCacheKeys(@PathParam("cacheName") String cacheName)
    {
        Set<String> cacheKeys = new TreeSet<>(redisCache.keys(cacheName + "*"));
        return AjaxResult.success(cacheKeys);
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/getValue/{cacheName}/{cacheKey}", method = RequestMethod.GET)
    public AjaxResult getCacheValue(@PathParam("cacheName") String cacheName, @PathParam("cacheKey") String cacheKey)
    {
        String cacheValue = redisCache.getCacheObject(cacheKey);
        SysCache sysCache = new SysCache(cacheName, cacheKey, cacheValue);
        return AjaxResult.success(sysCache);
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/clearCacheName/{cacheName}", method = RequestMethod.DELETE)
    public AjaxResult clearCacheName(@PathParam("cacheName") String cacheName)
    {
        Collection<String> cacheKeys = redisCache.keys(cacheName + "*");
        redisCache.deleteObject(cacheKeys);
        return AjaxResult.success();
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/clearCacheKey/{cacheKey}", method = RequestMethod.DELETE)
    public AjaxResult clearCacheKey(@PathParam("cacheKey") String cacheKey)
    {
        redisCache.deleteObject(cacheKey);
        return AjaxResult.success();
    }

    @SaCheckPermission("monitor:cache:list")
    @RequestMapping(value = "/clearCacheAll", method = RequestMethod.DELETE)
    public AjaxResult clearCacheAll()
    {
        Collection<String> cacheKeys = redisCache.keys("*");
        redisCache.deleteObject(cacheKeys);
        return AjaxResult.success();
    }
}
