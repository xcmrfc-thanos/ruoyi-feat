package com.ruoyi.framework.satoken;

import cn.dev33.satoken.dao.SaTokenDao;
import com.ruoyi.common.core.redis.RedisCache;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Sa-Token token/session 存储后端（委托给 {@link RedisCache}）。
 *
 * <p>String token-value 与 Object SaSession 均委托 RedisCache，
 * 由 feat.yaml {@code ruoyi.cache.mode} 统一控制后端：</p>
 * <ul>
 *   <li>{@code memory}（默认）：ConcurrentHashMap，重启后 token 失效。</li>
 *   <li>{@code redis}：Redisun 持久化，重启后 token 仍然有效，多实例共享。</li>
 * </ul>
 */
@Bean("tokenDao")
public class SaTokenDaoForFeat implements SaTokenDao {

    private static final String PREFIX = "satoken:";

    @Autowired
    private RedisCache redisCache;

    private static String k(String key) {
        return PREFIX + key;
    }

    // ===================== String token-value =====================

    @Override
    public String get(String key) {
        return redisCache.getCacheObject(k(key));
    }

    @Override
    public void set(String key, String value, long timeout) {
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            redisCache.setCacheObject(k(key), value);
        } else if (timeout > 0) {
            redisCache.setCacheObject(k(key), value, (int) timeout, TimeUnit.SECONDS);
        }
    }

    @Override
    public void update(String key, String value) {
        String fullKey = k(key);
        long ttl = redisCache.getExpire(fullKey);
        if (ttl > 0) {
            redisCache.setCacheObject(fullKey, value, (int) ttl, TimeUnit.SECONDS);
        } else {
            redisCache.setCacheObject(fullKey, value);
        }
    }

    @Override
    public void delete(String key) {
        redisCache.deleteObject(k(key));
    }

    @Override
    public long getTimeout(String key) {
        long ttl = redisCache.getExpire(k(key));
        if (ttl == 0) {
            return SaTokenDao.NOT_VALUE_EXPIRE;
        }
        if (ttl == -1) {
            return SaTokenDao.NEVER_EXPIRE;
        }
        return ttl;
    }

    @Override
    public void updateTimeout(String key, long timeout) {
        String fullKey = k(key);
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            redisCache.deleteObject(fullKey);
        } else if (timeout == SaTokenDao.NEVER_EXPIRE) {
            String val = redisCache.getCacheObject(fullKey);
            if (val != null) {
                redisCache.setCacheObject(fullKey, val);
            }
        } else if (timeout > 0) {
            redisCache.expire(fullKey, timeout, TimeUnit.SECONDS);
        }
    }

    // ===================== Object (SaSession) =====================

    @Override
    public Object getObject(String key) {
        return redisCache.getCacheObject(k(key));
    }

    @Override
    public void setObject(String key, Object value, long timeout) {
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            redisCache.setCacheObject(k(key), value);
        } else if (timeout > 0) {
            redisCache.setCacheObject(k(key), value, (int) timeout, TimeUnit.SECONDS);
        }
    }

    @Override
    public void updateObject(String key, Object value) {
        String fullKey = k(key);
        long ttl = redisCache.getExpire(fullKey);
        if (ttl > 0) {
            redisCache.setCacheObject(fullKey, value, (int) ttl, TimeUnit.SECONDS);
        } else {
            redisCache.setCacheObject(fullKey, value);
        }
    }

    @Override
    public void deleteObject(String key) {
        redisCache.deleteObject(k(key));
    }

    @Override
    public long getObjectTimeout(String key) {
        long ttl = redisCache.getExpire(k(key));
        if (ttl == 0) {
            return SaTokenDao.NOT_VALUE_EXPIRE;
        }
        if (ttl == -1) {
            return SaTokenDao.NEVER_EXPIRE;
        }
        return ttl;
    }

    @Override
    public void updateObjectTimeout(String key, long timeout) {
        String fullKey = k(key);
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            redisCache.deleteObject(fullKey);
        } else if (timeout == SaTokenDao.NEVER_EXPIRE) {
            Object val = redisCache.getCacheObject(fullKey);
            if (val != null) {
                redisCache.setCacheObject(fullKey, val);
            }
        } else if (timeout > 0) {
            redisCache.expire(fullKey, timeout, TimeUnit.SECONDS);
        }
    }

    // ===================== Search =====================

    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        Collection<String> fullKeys = redisCache.keys(PREFIX + prefix + "*");
        List<String> result = new ArrayList<>();
        for (String fullKey : fullKeys) {
            String shortKey = fullKey.substring(PREFIX.length());
            if (keyword == null || shortKey.contains(keyword)) {
                result.add(shortKey);
            }
        }
        if (sortType) {
            result.sort(String::compareTo);
        }
        int from = Math.min(Math.max(start, 0), result.size());
        int to = Math.min(from + Math.max(size, 0), result.size());
        return result.subList(from, to);
    }
}
