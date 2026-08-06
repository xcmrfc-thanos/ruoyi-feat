package com.ruoyi.common.core.cache;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import tech.smartboot.redisun.Redisun;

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
 * Redis 缓存实现（基于 Redisun）。
 *
 * <p>多实例共享场景使用。对象经 fastjson2 序列化（WriteClassName/SupportAutoType 还原类型），
 * 集合类型（List/Set/Map）整体序列化为单个 JSON 字符串存储。</p>
 *
 * <p>限制：</p>
 * <ul>
 *   <li>{@code keys()} 使用本地 key 注册表，仅匹配当前实例写入的 key（单实例场景完整可用）。</li>
 *   <li>Redisun 1.4.0 连接建立时不发送 AUTH，需连接无密码 Redis 或使用兼容版本。</li>
 * </ul>
 */
public class RedisCacheService implements ICacheService {

    private final Redisun redisun;
    private final Set<String> knownKeys = ConcurrentHashMap.newKeySet();

    public RedisCacheService(Redisun redisun) {
        this.redisun = redisun;
    }

    private String serialize(Object obj) {
        return JSON.toJSONString(obj, JSONWriter.Feature.WriteClassName);
    }

    @SuppressWarnings("unchecked")
    private <T> T deserialize(String json) {
        if (json == null) {
            return null;
        }
        return (T) JSON.parseObject(json, Object.class, JSONReader.Feature.SupportClassForName);
    }

    private int toSeconds(Integer timeout, TimeUnit unit) {
        if (timeout == null || timeout <= 0) {
            return -1;
        }
        long seconds = (unit == null ? TimeUnit.SECONDS : unit).toSeconds(timeout.longValue());
        return (int) Math.max(1, seconds);
    }

    @Override
    public <T> void setCacheObject(String key, T value) {
        setCacheObject(key, value, null, null);
    }

    @Override
    public <T> void setCacheObject(String key, T value, Integer timeout, TimeUnit unit) {
        redisun.set(key, serialize(value));
        int seconds = toSeconds(timeout, unit);
        if (seconds > 0) {
            redisun.expire(key, seconds);
        }
        knownKeys.add(key);
    }

    @Override
    public boolean expire(String key, long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    @Override
    public boolean expire(String key, long timeout, TimeUnit unit) {
        if (redisun.exists(key) > 0) {
            redisun.expire(key, (int) Math.max(1, unit.toSeconds(timeout)));
            return true;
        }
        return false;
    }

    @Override
    public long getExpire(String key) {
        return redisun.ttl(key);
    }

    @Override
    public Boolean hasKey(String key) {
        return redisun.exists(key) > 0;
    }

    @Override
    public <T> T getCacheObject(String key) {
        return deserialize(redisun.get(key));
    }

    @Override
    public boolean deleteObject(String key) {
        knownKeys.remove(key);
        return redisun.del(key) > 0;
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
        List<T> value = dataList == null ? new ArrayList<>() : dataList;
        setCacheObject(key, value);
        return value.size();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> getCacheList(String key) {
        T value = deserialize(redisun.get(key));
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
        T value = deserialize(redisun.get(key));
        return value instanceof Set ? (Set<T>) value : new HashSet<>();
    }

    @Override
    public <T> void setCacheMap(String key, Map<String, T> dataMap) {
        setCacheObject(key, dataMap);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Map<String, T> getCacheMap(String key) {
        T value = deserialize(redisun.get(key));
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
        Pattern regex = Pattern.compile(toRegex(pattern));
        List<String> matched = new ArrayList<>();
        for (String key : knownKeys) {
            if (regex.matcher(key).matches() && redisun.exists(key) > 0) {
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
}
