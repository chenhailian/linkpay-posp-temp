package com.linkpay.merchpool.frequency;

import com.linkpay.framework.util.Config;
import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.bean.MerchPoolBean;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.*;

/**
 * 商户池频率控制管理器 - Redis实现
 * 使用Redis实现，适用于集群部署场景
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2026-03-12
 */
public class RedisMerchFrequencyManager implements MerchFrequencyManager {

    private static final Log logger = LogFactory.getLog(RedisMerchFrequencyManager.class);

    /**
     * Redis Key前缀
     */
    private static final String KEY_PREFIX_USAGE = "merch:pool:usage:";
    private static final String KEY_PREFIX_NEXT_AVAILABLE = "merch:pool:next:";

    /**
     * Redis连接池
     */
    private JedisPool jedisPool;

    /**
     * 随机数生成器
     */
    private final Random random = new Random();

    /**
     * 构造函数 - 初始化 Redis连接池
     */
    public RedisMerchFrequencyManager() {
        try {
            JedisPoolConfig poolConfig = new JedisPoolConfig();
            // 最大连接数：根据并发量调整，默认 20
            poolConfig.setMaxTotal(20);
            // 最大空闲连接数
            poolConfig.setMaxIdle(10);
            // 最小空闲连接数
            poolConfig.setMinIdle(5);
            // 获取连接时的最大等待时间 (毫秒)
            poolConfig.setMaxWaitMillis(3000);
            // 借出连接时检查是否有效
            poolConfig.setTestOnBorrow(false);
            // 归还连接时检查是否有效
            poolConfig.setTestOnReturn(false);
            // 空闲时检查连接是否有效
            poolConfig.setTestWhileIdle(true);

//            poolConfig.setMaxTotal(50);
//            poolConfig.setMaxIdle(10);
//            poolConfig.setMinIdle(5);
//            poolConfig.setTestOnBorrow(true);
//            poolConfig.setTestOnReturn(true);
//            poolConfig.setTestWhileIdle(true);
            // 空闲连接回收时间 (毫秒)
            poolConfig.setTimeBetweenEvictionRunsMillis(60000);
            // 连接最小空闲时间 (毫秒)
            poolConfig.setMinEvictableIdleTimeMillis(180000);

            String host = Config.getMerchPoolFrequencyRedisHost();
            int port = Config.getMerchPoolFrequencyRedisPort();
            int timeout = Config.getMerchPoolFrequencyRedisTimeout();
            String password = Config.getMerchPoolFrequencyRedisPassword();
            int database = Config.getMerchPoolFrequencyRedisDatabase();

            if (password == null || password.trim().isEmpty()) {
                jedisPool = new JedisPool(poolConfig, host, port, timeout, null, database);
            } else {
                jedisPool = new JedisPool(poolConfig, host, port, timeout, password, database);
            }

            // 使用安全的日志打印方式（避免JPOS框架日志未初始化导致的问题）
            try {
                String logMsg = String.format("Redis连接池初始化成功：%s:%d, database=%d, maxTotal=%d, maxIdle=%d, minIdle=%d",
                        host, port, database,
                        poolConfig.getMaxTotal(),
                        poolConfig.getMaxIdle(),
                        poolConfig.getMinIdle());
                System.out.println(logMsg);
            } catch (Exception logEx) {
                // 如果日志打印失败，使用System.out作为备选（JPOS启动早期日志可能未就绪）
                System.err.println("[RedisMerchFrequencyManager] Redis连接池初始化成功: " + host + ":" + port);
            }
        } catch (Exception e) {
            // 使用双重日志策略确保错误信息能被记录
            String errorMsg = "Redis连接池初始化失败: " + e.getMessage();
            try {
                System.err.println(errorMsg);
            } catch (Exception logEx) {
                System.err.println("[RedisMerchFrequencyManager] " + errorMsg);
                e.printStackTrace();
            }
            throw new RuntimeException("Redis 初始化失败", e);
        }
    }

    @Override
    public boolean isMerchantAvailable(String deviceId, MerchPoolBean merch, MerchMccParamsBean mccParam, long currentTimeMillis) {
        // 1. 检查MCC参数是否有效
        if (mccParam == null || mccParam.getLeftIntervalSec() == null || mccParam.getRightIntervalSec() == null) {
            logger.debug("商户[" + deviceId + "]的MCC参数无效，视为可用");
            return true;
        }

        // 2. 检查lastHitEndTime（商户最后一次交易完成时间）
        if (merch.getLastHitTime() == null) {
            logger.debug("商户[" + deviceId + "]未被使用过，可用");
            return true;
        }

        try (Jedis jedis = jedisPool.getResource()) {
            // 3. 检查Redis中的下次可用时间
            String key = KEY_PREFIX_NEXT_AVAILABLE + deviceId;
            String nextAvailableTimeStr = jedis.get(key);

            if (nextAvailableTimeStr != null) {
                long nextAvailableTime = Long.parseLong(nextAvailableTimeStr);
                boolean available = currentTimeMillis >= nextAvailableTime;

                if (!available) {
                    long waitSeconds = (nextAvailableTime - currentTimeMillis) / 1000;
                    logger.debug("商户[" + deviceId + "]尚未释放，还需等待" + waitSeconds + "秒");
                } else {
                    logger.debug("商户[" + deviceId + "]已释放，可用");
                }
                return available;
            }

            // 4. 如果Redis中没有记录，则根据lastHitEndTime判断
            long lastHitTimeMillis = merch.getLastHitTime().getTime();

            // 计算平均间隔时间
            int avgIntervalSec = (mccParam.getLeftIntervalSec() + mccParam.getRightIntervalSec()) / 2;
            long requiredWaitMillis = avgIntervalSec * 1000L;

            boolean available = (currentTimeMillis - lastHitTimeMillis) >= requiredWaitMillis;

            if (!available) {
                long waitSeconds = (lastHitTimeMillis + requiredWaitMillis - currentTimeMillis) / 1000;
                logger.debug("商户[" + deviceId + "]距离上次释放时间不足，还需等待" + waitSeconds + "秒");
            } else {
                logger.debug("商户[" + deviceId + "]距离上次释放时间充足，可用");
            }

            return available;
        } catch (Exception e) {
            logger.error("检查商户可用性失败，deviceId=" + deviceId, e);
            return true;  // 发生异常时返回可用，避免阻塞业务
        }
    }

    @Override
    public int recordMerchantUsage(String deviceId, String mccCode, MerchMccParamsBean mccParam, long currentTimeMillis) {
        try (Jedis jedis = jedisPool.getResource()) {
            // 1. 生成随机最小间隔时间（使用正态分布）
            int intervalSec = generateRandomInterval(mccParam.getLeftIntervalSec(), mccParam.getRightIntervalSec());

            // 2. 记录使用（使用ZADD存储时间序列数据）
            String usageKey = KEY_PREFIX_USAGE + deviceId;
            jedis.zadd(usageKey, currentTimeMillis, currentTimeMillis + ":" + mccCode);
            jedis.expire(usageKey, 24 * 60 * 60);  // 24小时过期

            // 3. 记录下次可用时间
            long nextAvailableTime = currentTimeMillis + (intervalSec * 1000L);
            String nextAvailableKey = KEY_PREFIX_NEXT_AVAILABLE + deviceId;
            jedis.setex(nextAvailableKey, intervalSec + 3600, String.valueOf(nextAvailableTime));  // 设置过期时间为间隔时间+1小时

            logger.info("记录商户[" + deviceId + "]使用，MCC[" + mccCode + "]，随机间隔[" + intervalSec + "]秒，下次可用时间：" +
                       new Date(nextAvailableTime));

            return intervalSec;
        } catch (Exception e) {
            logger.error("记录商户使用失败，deviceId=" + deviceId, e);
            return (mccParam.getLeftIntervalSec() + mccParam.getRightIntervalSec()) / 2;  // 返回平均值
        }
    }

    @Override
    public void releaseMerchant(String deviceId, long updateTimeMillis) {
        // Redis版本不需要显式释放，依赖TTL自动过期
        logger.info("商户[" + deviceId + "]交易完成，释放时间：" + new Date(updateTimeMillis));
    }

    @Override
    public int getMerchantWeight(String deviceId, long currentTimeMillis, int windowSec) {
        try (Jedis jedis = jedisPool.getResource()) {
            // 统计时间窗口内的使用次数
            String usageKey = KEY_PREFIX_USAGE + deviceId;
            long windowStartTime = currentTimeMillis - (windowSec * 1000L);

            // 使用ZCOUNT统计指定时间范围内的记录数
            Long count = jedis.zcount(usageKey, windowStartTime, currentTimeMillis);

            // 根据使用次数计算权重
            int weight = (int) Math.min(count * 10, 100);

            logger.debug("商户[" + deviceId + "]在窗口[" + windowSec + "秒]内使用次数[" + count + "]，权重[" + weight + "]");

            return weight;
        } catch (Exception e) {
            logger.error("获取商户权重失败，deviceId=" + deviceId, e);
            return 0;  // 发生异常时返回0
        }
    }

    @Override
    public void rollbackMerchantUsage(String deviceId, long currentTimeMillis) {
        try (Jedis jedis = jedisPool.getResource()) {
            String usageKey = KEY_PREFIX_USAGE + deviceId;

            // 获取最近的一条使用记录
            // 使用 ZREVRANGE 获取分数最高的记录（即最近的时间戳）
            Set<String> latestRecords = jedis.zrevrange(usageKey, 0, 0);

            if (latestRecords == null || latestRecords.isEmpty()) {
                logger.debug("商户[" + deviceId + "]无使用记录，无需回滚");
                return;
            }

            // 移除最近的使用记录
            // 业务意图：失败交易不应影响权重计算，但最小间隔时间锁定仍然保留
            String latestRecord = latestRecords.iterator().next();
            jedis.zrem(usageKey, latestRecord);

            logger.info("回滚商户[" + deviceId + "]使用记录，记录：" + latestRecord);
        } catch (Exception e) {
            logger.error("回滚商户使用记录失败，deviceId=" + deviceId, e);
        }
    }

    @Override
    public void cleanExpiredData() {
        try (Jedis jedis = jedisPool.getResource()) {
            long currentTimeMillis = System.currentTimeMillis();
            long maxRetentionMillis = 24 * 60 * 60 * 1000L;  // 保留24小时
            long cutoffTime = currentTimeMillis - maxRetentionMillis;

            logger.info("开始清理Redis过期数据...");

            // 获取所有使用记录的key
            Set<String> usageKeys = jedis.keys(KEY_PREFIX_USAGE + "*");
            int cleanedRecordCount = 0;

            for (String key : usageKeys) {
                // 移除过期记录
                Long removed = jedis.zremrangeByScore(key, 0, cutoffTime);
                cleanedRecordCount += removed;

                // 如果key中没有数据了，删除key
                if (jedis.zcard(key) == 0) {
                    jedis.del(key);
                }
            }

            logger.info("清理完成，移除记录数[" + cleanedRecordCount + "]");
        } catch (Exception e) {
            logger.error("清理Redis过期数据失败", e);
        }
    }

    /**
     * 使用正态分布生成随机间隔时间
     *
     * @param leftSec 左区间(秒)
     * @param rightSec 右区间(秒)
     * @return 随机间隔时间(秒)
     */
    private int generateRandomInterval(int leftSec, int rightSec) {
        if (leftSec <= 0 || rightSec <= 0 || leftSec > rightSec) {
            logger.warn("间隔时间参数无效，使用默认值60秒");
            return 60;
        }

        // 使用正态分布
        double mean = (leftSec + rightSec) / 2.0;
        double stdDev = (rightSec - leftSec) / 6.0;

        double gaussian = random.nextGaussian();
        double result = mean + gaussian * stdDev;

        int intervalSec = (int) Math.round(result);
        intervalSec = Math.max(leftSec, Math.min(rightSec, intervalSec));

        return intervalSec;
    }

    /**
     * 关闭连接池
     */
    public void close() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
            logger.info("Redis连接池已关闭");
        }
    }
}
