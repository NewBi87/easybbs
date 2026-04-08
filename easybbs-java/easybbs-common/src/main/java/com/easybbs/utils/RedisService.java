package com.easybbs.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 提供通用的Redis操作方法，支持旁路缓存模式
 *
 * 缓存策略说明：
 * - 查询数据时：先查Redis，不存在则查询数据库，并存入Redis
 * - 新增/编辑/删除数据时：操作数据库后，立即删除对应Redis缓存
 *
 * 使用TimeUnit作为时间单位参数，提供更精确的时间控制
 */
@Component
public class RedisService {

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置缓存数据（不指定过期时间，永久保存）
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            logger.error("Redis set error, key: {}", key, e);
        }
    }

    /**
     * 设置缓存数据（指定过期时间）
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间数值
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
        } catch (Exception e) {
            logger.error("Redis set with timeout error, key: {}, timeout: {}", key, timeout, e);
        }
    }

    /**
     * 设置缓存数据（指定过期时间，单位：秒）
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间（秒）
     */
    public void setex(String key, Object value, long timeout) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("Redis setex error, key: {}, timeout: {}", key, timeout, e);
        }
    }

    /**
     * 获取缓存数据
     *
     * @param key 缓存键
     * @return 缓存值，不存在返回null
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        try {
            return (T) redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.error("Redis get error, key: {}", key, e);
            return null;
        }
    }

    /**
     * 删除缓存数据
     *
     * @param key 缓存键
     * @return 是否删除成功
     */
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            logger.error("Redis delete error, key: {}", key, e);
            return false;
        }
    }

    /**
     * 批量删除缓存数据
     *
     * @param keys 缓存键数组
     * @return 删除的数量
     */
    public Long deleteBatch(String... keys) {
        try {
            if (keys != null && keys.length > 0) {
                return redisTemplate.delete(java.util.Arrays.asList(keys));
            }
            return 0L;
        } catch (Exception e) {
            logger.error("Redis deleteBatch error", e);
            return 0L;
        }
    }

    /**
     * 判断缓存键是否存在
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            logger.error("Redis hasKey error, key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置缓存键的过期时间
     *
     * @param key      缓存键
     * @param timeout  过期时间数值
     * @param timeUnit 时间单位
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        try {
            return redisTemplate.expire(key, timeout, timeUnit);
        } catch (Exception e) {
            logger.error("Redis expire error, key: {}, timeout: {}", key, timeout, e);
            return false;
        }
    }

    /**
     * 获取缓存键的剩余过期时间
     *
     * @param key 缓存键
     * @return 剩余时间（秒），-1表示永久，-2表示不存在
     */
    public Long getExpire(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("Redis getExpire error, key: {}", key, e);
            return -2L;
        }
    }

    /**
     * 如果键不存在，则设置缓存数据（原子操作）
     * 常用于实现分布式锁或防止缓存击穿
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param timeout  过期时间（秒）
     * @return 是否设置成功
     */
    public Boolean setIfAbsent(String key, Object value, long timeout) {
        try {
            return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("Redis setIfAbsent error, key: {}", key, e);
            return false;
        }
    }

    /**
     * 如果键存在，则更新缓存数据（原子操作）
     *
     * @param key   缓存键
     * @param value 缓存值
     * @return 是否更新成功
     */
    public Boolean setIfPresent(String key, Object value) {
        try {
            return redisTemplate.opsForValue().setIfPresent(key, value);
        } catch (Exception e) {
            logger.error("Redis setIfPresent error, key: {}", key, e);
            return false;
        }
    }

    /**
     * 递增操作
     *
     * @param key   缓存键
     * @param delta 递增步长
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        try {
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            logger.error("Redis increment error, key: {}", key, e);
            return null;
        }
    }

    /**
     * 递减操作
     *
     * @param key   缓存键
     * @param delta 递减步长
     * @return 递减后的值
     */
    public Long decrement(String key, long delta) {
        try {
            return redisTemplate.opsForValue().decrement(key, delta);
        } catch (Exception e) {
            logger.error("Redis decrement error, key: {}", key, e);
            return null;
        }
    }

    // ==================== 缓存Key常量定义 ====================
    // 帖子相关缓存Key前缀
    public static final String ARTICLE_HOT_LIST_KEY = "article:hot:list";          // 热门帖子列表缓存
    public static final String ARTICLE_DETAIL_KEY_PREFIX = "article:detail:";     // 单篇帖子详情缓存前缀
    public static final String COMMENT_LIST_KEY_PREFIX = "comment:list:";         // 帖子对应回复列表缓存前缀

    // 缓存过期时间常量（秒）
    public static final long ARTICLE_HOT_LIST_EXPIRE = 600;    // 热门帖子列表缓存：10分钟
    public static final long ARTICLE_DETAIL_EXPIRE = 1200;    // 单篇帖子详情缓存：20分钟
    public static final long COMMENT_LIST_EXPIRE = 120;       // 回复列表缓存：2分钟

    /**
     * 构建帖子详情缓存Key
     *
     * @param articleId 帖子ID
     * @return 完整的缓存Key
     */
    public static String buildArticleDetailKey(String articleId) {
        return ARTICLE_DETAIL_KEY_PREFIX + articleId;
    }

    /**
     * 构建帖子回复列表缓存Key
     *
     * @param articleId 帖子ID
     * @return 完整的缓存Key
     */
    public static String buildCommentListKey(String articleId) {
        return COMMENT_LIST_KEY_PREFIX + articleId;
    }
}
