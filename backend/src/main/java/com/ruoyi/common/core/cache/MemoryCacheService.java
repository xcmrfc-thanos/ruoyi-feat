package com.ruoyi.common.core.cache;

import com.alibaba.fastjson2.JSON;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 进程内缓存实现（基于 Caffeine）。
 *
 * <p>相比原生 ConcurrentHashMap，增加了：</p>
 * <ul>
 *   <li>容量上限与 W-TinyLFU 驱逐策略，防止内存无限增长。</li>
 *   <li>过期项自动清理（不仅仅是惰性清理）。</li>
 *   <li>缓存命中率统计。</li>
 * </ul>
 */
public class MemoryCacheService implements ICacheService {

    private final com.github.benmanes.caffeine.cache.Cache<String, Entry> cache;

    public MemoryCacheService() {
        this(10_000);
    }

    public MemoryCacheService(int maxSize) {
        this.cache = Caffeine.newBuilder()
                .maximumSize(Math.max(1, maxSize))
                .expireAfter(new EntryExpiry())
                .recordStats()
                .build();
    }

    private static final class Entry {
        final Object value;
        final long expireAt;

        Entry(Object value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return expireAt > 0 && System.currentTimeMillis() > expireAt;
        }
    }

    private static final class EntryExpiry implements Expiry<String, Entry> {
        @Override
        public long expireAfterCreate(String key, Entry entry, long currentTime) {
            return toDuration(entry.expireAt);
        }

        @Override
        public long expireAfterUpdate(String key, Entry entry, long currentTime, long currentDuration) {
            return toDuration(entry.expireAt);
        }

        @Override
        public long expireAfterRead(String key, Entry entry, long currentTime, long currentDuration) {
            return currentDuration;
        }

        private long toDuration(long expireAt) {
            if (expireAt <= 0) {
                return Long.MAX_VALUE;
            }
            long remaining = expireAt - System.currentTimeMillis();
            return remaining > 0 ? TimeUnit.MILLISECONDS.toNanos(remaining) : 0;
        }
    }

    private long toExpireAt(Integer timeout, TimeUnit unit) {
        if (timeout == null) {
            return 0L;
        }
        long millis = (unit == null ? TimeUnit.SECONDS : unit).toMillis(timeout.longValue());
        return System.currentTimeMillis() + millis;
    }

    @SuppressWarnings("unchecked")
    private <T> T get(String key) {
        Entry entry = cache.getIfPresent(key);
        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                cache.invalidate(key);
            }
            return null;
        }
        return (T) entry.value;
    }

    @Override
    public <T> void setCacheObject(String key, T value) {
        setCacheObject(key, value, null, null);
    }

    @Override
    public <T> void setCacheObject(String key, T value, Integer timeout, TimeUnit unit) {
        cache.put(key, new Entry(value, toExpireAt(timeout, unit)));
    }

    @Override
    public boolean expire(String key, long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    @Override
    public boolean expire(String key, long timeout, TimeUnit unit) {
        Entry entry = cache.getIfPresent(key);
        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                cache.invalidate(key);
            }
            return false;
        }
        long millis = (unit == null ? TimeUnit.SECONDS : unit).toMillis(timeout);
        cache.put(key, new Entry(entry.value, System.currentTimeMillis() + millis));
        return true;
    }

    @Override
    public long getExpire(String key) {
        Entry entry = cache.getIfPresent(key);
        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                cache.invalidate(key);
            }
            return 0L;
        }
        if (entry.expireAt == 0L) {
            return -1L;
        }
        return Math.max(0L, (entry.expireAt - System.currentTimeMillis()) / 1000L);
    }

    @Override
    public Boolean hasKey(String key) {
        return get(key) != null;
    }

    @Override
    public <T> T getCacheObject(String key) {
        return get(key);
    }

    @Override
    public boolean deleteObject(String key) {
        return cache.asMap().remove(key) != null;
    }

    @Override
    public boolean deleteObject(Collection<?> keys) {
        if (keys == null || keys.isEmpty()) {
            return false;
        }
        boolean changed = false;
        for (Object key : keys) {
            changed |= deleteObject(String.valueOf(key));
        }
        return changed;
    }

    @Override
    public <T> long setCacheList(String key, List<T> dataList) {
        List<T> value = dataList == null ? new ArrayList<>() : new ArrayList<>(dataList);
        setCacheObject(key, value);
        return value.size();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> getCacheList(String key) {
        Object value = get(key);
        return value instanceof List ? (List<T>) value : new ArrayList<>();
    }

    @Override
    public <T> Set<T> setCacheSet(String key, Set<T> dataSet) {
        Set<T> value = dataSet == null ? new HashSet<>() : new HashSet<>(dataSet);
        setCacheObject(key, value);
        return value;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Set<T> getCacheSet(String key) {
        Object value = get(key);
        return value instanceof Set ? (Set<T>) value : new HashSet<>();
    }

    @Override
    public <T> void setCacheMap(String key, Map<String, T> dataMap) {
        setCacheObject(key, dataMap == null ? new ConcurrentHashMap<>() : new ConcurrentHashMap<>(dataMap));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Map<String, T> getCacheMap(String key) {
        Object value = get(key);
        return value instanceof Map ? (Map<String, T>) value : new ConcurrentHashMap<>();
    }

    @Override
    public <T> void setCacheMapValue(String key, String hashKey, T value) {
        Map<String, T> map = getCacheMap(key);
        map.put(hashKey, value);
        setCacheMap(key, map);
    }

    @Override
    public <T> T getCacheMapValue(String key, String hashKey) {
        Map<String, T> map = getCacheMap(key);
        return map.get(hashKey);
    }

    @Override
    public <T> List<T> getMultiCacheMapValue(String key, Collection<Object> hashKeys) {
        Map<String, T> map = getCacheMap(key);
        List<T> result = new ArrayList<>();
        for (Object hashKey : hashKeys) {
            result.add(map.get(String.valueOf(hashKey)));
        }
        return result;
    }

    @Override
    public boolean deleteCacheMapValue(String key, String hashKey) {
        Map<String, Object> map = getCacheMap(key);
        boolean changed = map.remove(hashKey) != null;
        if (changed) {
            setCacheMap(key, map);
        }
        return changed;
    }

    @Override
    public Collection<String> keys(String pattern) {
        cache.cleanUp();
        Pattern regex = Pattern.compile(toRegex(pattern));
        List<String> matched = new ArrayList<>();
        for (String key : cache.asMap().keySet()) {
            if (regex.matcher(key).matches() && hasKey(key)) {
                matched.add(key);
            }
        }
        return matched;
    }

    private String toRegex(String pattern) {
        StringBuilder regex = new StringBuilder();
        for (char value : pattern.toCharArray()) {
            if (value == '*') {
                regex.append(".*");
            } else {
                regex.append(Pattern.quote(String.valueOf(value)));
            }
        }
        return regex.toString();
    }

    @Override
    public String toJson(Object obj) {
        return JSON.toJSONString(obj);
    }

    /**
     * 返回缓存统计信息（命中率、命中次数、未命中次数、当前条目数）。
     */
    public com.github.benmanes.caffeine.cache.stats.CacheStats stats() {
        return cache.stats();
    }
}
