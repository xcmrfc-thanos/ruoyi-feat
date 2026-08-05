package com.ruoyi.framework.satoken;

import cn.dev33.satoken.dao.SaTokenDao;
import tech.smartboot.feat.cloud.annotation.Bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sa-Token token/session 存储后端。
 *
 * <p>原实现依赖 Redisun，但 Redisun 1.4.0 连接建立时不发送 AUTH，无法连接开启
 * requirepass 的 Redis。故改用 {@link FeatRedisClient}（原生 RESP2 + AUTH）。
 * Redis TTL 语义与 Sa-Token 常量天然对齐：-2=键不存在(NOT_VALUE_EXPIRE)，
 * -1=无过期(NEVER_EXPIRE)，正数=剩余秒数。</p>
 *
 * <p>searchData（在线用户检索）用进程内 key 集合近似，联调期可用。</p>
 *
 * <p>Object（SaSession）走进程内 Map：SaSession 含动态数据，fastjson2 序列化异常，
 * 联调期单实例用内存存储；String token-value（登录凭证）走 Redis 持久化。</p>
 */
@Bean("tokenDao")
public class SaTokenDaoForFeat implements SaTokenDao {
    private static final String PREFIX = "ruoyi-feat:satoken:";

    private final FeatRedisClient redis = new FeatRedisClient();
    private final Set<String> keys = ConcurrentHashMap.newKeySet();

    // SaSession 等对象存储：进程内（含过期），单实例联调可用。
    private final Map<String, ObjEntry> objStore = new ConcurrentHashMap<>();

    private static final class ObjEntry {
        final Object value;
        final long expireAt; // 0 = 永不过期

        ObjEntry(Object value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return expireAt > 0 && System.currentTimeMillis() > expireAt;
        }
    }

    private static long toExpireAt(long timeout) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            return 0L;
        }
        if (timeout <= 0) {
            return 0L;
        }
        return System.currentTimeMillis() + timeout * 1000L;
    }

    @Override
    public String get(String key) {
        try {
            return (String) redis.send("GET", PREFIX + key);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void set(String key, String value, long timeout) {
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        String redisKey = PREFIX + key;
        try {
            if (timeout == SaTokenDao.NEVER_EXPIRE) {
                redis.send("SET", redisKey, value);
            } else if (timeout > 0) {
                redis.send("SET", redisKey, value, "EX", String.valueOf(timeout));
            }
            keys.add(key);
        } catch (Exception e) {
            throw new RuntimeException("SaTokenDao set failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(String key, String value) {
        try {
            // KEEPTTL 保留原有过期时间（Redis 6.0+，本机 Redis 7.2 支持）
            redis.send("SET", PREFIX + key, value, "KEEPTTL");
        } catch (Exception e) {
            throw new RuntimeException("SaTokenDao update failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            redis.send("DEL", PREFIX + key);
        } catch (Exception e) {
            throw new RuntimeException("SaTokenDao delete failed: " + e.getMessage(), e);
        }
        keys.remove(key);
    }

    @Override
    public long getTimeout(String key) {
        try {
            Object resp = redis.send("TTL", PREFIX + key);
            if (resp instanceof Long) {
                return (Long) resp;
            }
        } catch (Exception e) {
            // fall through
        }
        return SaTokenDao.NOT_VALUE_EXPIRE;
    }

    @Override
    public void updateTimeout(String key, long timeout) {
        String redisKey = PREFIX + key;
        try {
            if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
                redis.send("DEL", redisKey);
            } else if (timeout == SaTokenDao.NEVER_EXPIRE) {
                redis.send("PERSIST", redisKey);
            } else if (timeout > 0) {
                redis.send("EXPIRE", redisKey, String.valueOf(timeout));
            }
        } catch (Exception e) {
            throw new RuntimeException("SaTokenDao updateTimeout failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Object getObject(String key) {
        ObjEntry e = objStore.get(key);
        if (e == null) {
            return null;
        }
        if (e.isExpired()) {
            objStore.remove(key, e);
            return null;
        }
        return e.value;
    }

    @Override
    public void setObject(String key, Object value, long timeout) {
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        objStore.put(key, new ObjEntry(value, toExpireAt(timeout)));
    }

    @Override
    public void updateObject(String key, Object value) {
        ObjEntry e = objStore.get(key);
        long expireAt = (e != null) ? e.expireAt : 0L;
        objStore.put(key, new ObjEntry(value, expireAt));
    }

    @Override
    public void deleteObject(String key) {
        objStore.remove(key);
    }

    @Override
    public long getObjectTimeout(String key) {
        ObjEntry e = objStore.get(key);
        if (e == null || e.isExpired()) {
            if (e != null) {
                objStore.remove(key, e);
            }
            return SaTokenDao.NOT_VALUE_EXPIRE;
        }
        if (e.expireAt == 0L) {
            return SaTokenDao.NEVER_EXPIRE;
        }
        return Math.max(0L, (e.expireAt - System.currentTimeMillis()) / 1000L);
    }

    @Override
    public void updateObjectTimeout(String key, long timeout) {
        ObjEntry e = objStore.get(key);
        if (e == null || e.isExpired()) {
            return;
        }
        if (timeout == SaTokenDao.NOT_VALUE_EXPIRE) {
            objStore.remove(key);
        } else {
            objStore.put(key, new ObjEntry(e.value, toExpireAt(timeout)));
        }
    }

    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        List<String> result = new ArrayList<>();
        for (String key : keys) {
            if (key.startsWith(prefix) && (keyword == null || key.contains(keyword)) && get(key) != null) {
                result.add(key);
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
