package com.ruoyi.common.core.cache;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务抽象接口。
 *
 * <p>提供两种实现，通过 feat.yaml {@code ruoyi.cache.mode} 切换：</p>
 * <ul>
 *   <li>{@code memory}（默认）：{@link MemoryCacheService}，进程内 ConcurrentHashMap，单实例零依赖。</li>
 *   <li>{@code redis}：{@link RedisCacheService}，基于 Redisun，多实例共享。</li>
 * </ul>
 *
 * <p>消费者统一依赖 {@link com.ruoyi.common.core.redis.RedisCache}（委托器），
 * 由其在 @PostConstruct 阶段按配置选择后端实现。</p>
 */
public interface ICacheService {

    <T> void setCacheObject(String key, T value);

    <T> void setCacheObject(String key, T value, Integer timeout, TimeUnit unit);

    boolean expire(String key, long timeout);

    boolean expire(String key, long timeout, TimeUnit unit);

    long getExpire(String key);

    Boolean hasKey(String key);

    <T> T getCacheObject(String key);

    boolean deleteObject(String key);

    boolean deleteObject(Collection<?> keys);

    <T> long setCacheList(String key, List<T> dataList);

    <T> List<T> getCacheList(String key);

    <T> Set<T> setCacheSet(String key, Set<T> dataSet);

    <T> Set<T> getCacheSet(String key);

    <T> void setCacheMap(String key, Map<String, T> dataMap);

    <T> Map<String, T> getCacheMap(String key);

    <T> void setCacheMapValue(String key, String hashKey, T value);

    <T> T getCacheMapValue(String key, String hashKey);

    <T> List<T> getMultiCacheMapValue(String key, Collection<Object> hashKeys);

    boolean deleteCacheMapValue(String key, String hashKey);

    Collection<String> keys(String pattern);

    String toJson(Object obj);
}
