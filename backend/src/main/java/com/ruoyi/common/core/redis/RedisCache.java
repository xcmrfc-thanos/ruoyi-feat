package com.ruoyi.common.core.redis;

import com.ruoyi.common.core.cache.ICacheService;
import com.ruoyi.common.core.cache.MemoryCacheService;
import com.ruoyi.common.core.cache.RedisCacheService;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;
import tech.smartboot.feat.cloud.annotation.Value;
import tech.smartboot.redisun.Redisun;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 缓存门面（委托器）。
 *
 * <p>消费者统一注入 {@link RedisCache}，由其在 @PostConstruct 阶段按
 * {@code ruoyi.cache.mode}（feat.yaml）选择后端：</p>
 * <ul>
 *   <li>{@code memory}（默认）→ {@link MemoryCacheService}，进程内 Caffeine 缓存，带容量上限与自动过期清理。</li>
 *   <li>{@code redis} → {@link RedisCacheService}，基于 Redisun，多实例共享。</li>
 * </ul>
 *
 * <p>历史名称保留为 RedisCache 以避免消费者大量改动；实际后端由配置决定。</p>
 */
@Bean
public class RedisCache implements ICacheService {

    @Value("${ruoyi.cache.mode:memory}")
    private String cacheMode;

    @Value("${feat.redis.address:127.0.0.1:6379}")
    private String redisAddress;

    @Value("${feat.redis.password:}")
    private String redisPassword;

    @Value("${feat.redis.username:default}")
    private String redisUsername;

    @Value("${feat.redis.database:0}")
    private int redisDatabase;

    @Value("${ruoyi.cache.memory.max-size:10000}")
    private int memoryMaxSize;

    private ICacheService backend;

    public void setCacheMode(String cacheMode) {
        this.cacheMode = cacheMode;
    }

    public void setRedisAddress(String redisAddress) {
        this.redisAddress = redisAddress;
    }

    public void setRedisPassword(String redisPassword) {
        this.redisPassword = redisPassword;
    }

    public void setRedisUsername(String redisUsername) {
        this.redisUsername = redisUsername;
    }

    public void setRedisDatabase(int redisDatabase) {
        this.redisDatabase = redisDatabase;
    }

    public void setMemoryMaxSize(int memoryMaxSize) {
        this.memoryMaxSize = memoryMaxSize;
    }

    @PostConstruct
    public void init() {
        if ("redis".equalsIgnoreCase(cacheMode)) {
            Redisun redisun = Redisun.create(opt -> {
                opt.setAddress(redisAddress);
                if (redisPassword != null && !redisPassword.isEmpty()) {
                    opt.setPassword(redisPassword);
                    // Redisun 1.4.0 的 HELLO 命令要求 AUTH 必须同时提供 username 与 password，
                    // 否则服务端会把 password 当成 username，把 SETNAME 当成 password，
                    // 进而抛出 ERR Syntax error in HELLO option 'redisun'。
                    opt.setUsername(redisUsername == null || redisUsername.isEmpty() ? "default" : redisUsername);
                }
                opt.setDatabase(redisDatabase);
            });
            backend = new RedisCacheService(redisun);
            System.out.println("[RedisCache] mode=redis, address=" + redisAddress);
        } else {
            backend = new MemoryCacheService(memoryMaxSize);
            System.out.println("[RedisCache] mode=memory (in-process), maxSize=" + memoryMaxSize);
        }
    }

    @Override
    public <T> void setCacheObject(String key, T value) {
        backend.setCacheObject(key, value);
    }

    @Override
    public <T> void setCacheObject(String key, T value, Integer timeout, TimeUnit unit) {
        backend.setCacheObject(key, value, timeout, unit);
    }

    @Override
    public boolean expire(String key, long timeout) {
        return backend.expire(key, timeout);
    }

    @Override
    public boolean expire(String key, long timeout, TimeUnit unit) {
        return backend.expire(key, timeout, unit);
    }

    @Override
    public long getExpire(String key) {
        return backend.getExpire(key);
    }

    @Override
    public Boolean hasKey(String key) {
        return backend.hasKey(key);
    }

    @Override
    public <T> T getCacheObject(String key) {
        return backend.getCacheObject(key);
    }

    @Override
    public boolean deleteObject(String key) {
        return backend.deleteObject(key);
    }

    @Override
    public boolean deleteObject(Collection<?> keys) {
        return backend.deleteObject(keys);
    }

    @Override
    public <T> long setCacheList(String key, List<T> dataList) {
        return backend.setCacheList(key, dataList);
    }

    @Override
    public <T> List<T> getCacheList(String key) {
        return backend.getCacheList(key);
    }

    @Override
    public <T> Set<T> setCacheSet(String key, Set<T> dataSet) {
        return backend.setCacheSet(key, dataSet);
    }

    @Override
    public <T> Set<T> getCacheSet(String key) {
        return backend.getCacheSet(key);
    }

    @Override
    public <T> void setCacheMap(String key, Map<String, T> dataMap) {
        backend.setCacheMap(key, dataMap);
    }

    @Override
    public <T> Map<String, T> getCacheMap(String key) {
        return backend.getCacheMap(key);
    }

    @Override
    public <T> void setCacheMapValue(String key, String hashKey, T value) {
        backend.setCacheMapValue(key, hashKey, value);
    }

    @Override
    public <T> T getCacheMapValue(String key, String hashKey) {
        return backend.getCacheMapValue(key, hashKey);
    }

    @Override
    public <T> List<T> getMultiCacheMapValue(String key, Collection<Object> hashKeys) {
        return backend.getMultiCacheMapValue(key, hashKeys);
    }

    @Override
    public boolean deleteCacheMapValue(String key, String hashKey) {
        return backend.deleteCacheMapValue(key, hashKey);
    }

    @Override
    public Collection<String> keys(String pattern) {
        return backend.keys(pattern);
    }

    @Override
    public String toJson(Object obj) {
        return backend.toJson(obj);
    }
}
