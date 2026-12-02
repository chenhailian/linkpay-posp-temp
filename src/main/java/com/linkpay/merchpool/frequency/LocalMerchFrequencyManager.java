package com.linkpay.merchpool.frequency;

import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.bean.MerchPoolBean;
import com.linkpay.merchpool.service.MerchPoolService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 商户池频率控制管理器 - 本地缓存实现
 * 使用ConcurrentHashMap实现，适用于单机部署场景
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2026-03-12
 */
public class LocalMerchFrequencyManager implements MerchFrequencyManager {

    private static final Log logger = LogFactory.getLog(LocalMerchFrequencyManager.class);

    /**
     * 商户池业务处理层（用于数据库操作）
     */
    private final MerchPoolService merchPoolService;

    /**
     * 商户使用记录
     * Key: deviceId
     * Value: 使用记录列表（用于权重计算）
     */
    private final ConcurrentHashMap<String, List<UsageRecord>> usageRecordsMap = new ConcurrentHashMap<>();

    /**
     * 商户锁映射（每个deviceId一把锁）
     */
    private final ConcurrentHashMap<String, Lock> deviceLocks = new ConcurrentHashMap<>();

    /**
     * 商户下次可用时间缓存
     * Key: deviceId
     * Value: 下次可用的时间戳(毫秒)
     *
     * 说明：这是数据库 next_allow_time 字段的内存缓存，
     * 用于提高查询性能。数据以数据库为准，内存仅作缓存。
     */
    private final ConcurrentHashMap<String, Long> nextAvailableTimeCache = new ConcurrentHashMap<>();

    /**
     * 使用正态分布的随机数生成器
     */
    private final Random random = new Random();

    /**
     * 构造方法
     */
    public LocalMerchFrequencyManager() {
        this.merchPoolService = new MerchPoolService(logger);
        logger.info("LocalMerchFrequencyManager 初始化完成（数据库为主，内存为缓存模式）");
    }

    /**
     * 使用记录内部类
     */
    private static class UsageRecord {
        long timestamp;  // 使用时间戳(毫秒)
        String mccCode;  // MCC码

        UsageRecord(long timestamp, String mccCode) {
            this.timestamp = timestamp;
            this.mccCode = mccCode;
        }
    }

    /**
     * 检查商户是否可用
     *
     * 方案2实现：数据库为主，内存为缓存
     * - 先查内存缓存，提高性能
     * - 缓存未命中则查数据库，并同步到缓存
     * - 数据以数据库 next_allow_time 字段为准
     *
     * @param deviceId         商户设备ID
     * @param merch            商户池Bean（包含数据库中的 nextAllowTime）
     * @param mccParam         MCC参数
     * @param currentTimeMillis 当前时间戳(毫秒)
     * @return true-可用，false-不可用
     */
    @Override
    public boolean isMerchantAvailable(String deviceId, MerchPoolBean merch, MerchMccParamsBean mccParam, long currentTimeMillis) {
        // 1. 检查MCC参数是否有效
        if (mccParam == null || mccParam.getLeftIntervalSec() == null || mccParam.getRightIntervalSec() == null) {
            logger.debug("商户[" + deviceId + "]的MCC参数无效，视为可用");
            return true;
        }

        // 2. 先查内存缓存
        Long nextAvailableTime = nextAvailableTimeCache.get(deviceId);

        if (nextAvailableTime != null) {
            // 缓存命中，直接判断
            boolean available = currentTimeMillis >= nextAvailableTime;
            if (!available) {
                long waitSeconds = (nextAvailableTime - currentTimeMillis) / 1000;
                logger.debug("商户[" + deviceId + "]缓存命中，尚未释放，还需等待" + waitSeconds + "秒");
            } else {
                logger.debug("商户[" + deviceId + "]缓存命中，已释放，可用");
            }
            return available;
        }

        // 3. 缓存未命中，使用数据库中的 nextAllowTime
        //    业务意图：数据库是唯一数据源，内存只是缓存
        Date dbNextAllowTime = merch.getNextAllowTime();

        if (dbNextAllowTime == null) {
            // 数据库中也没有记录，说明商户从未被使用或已过期，可用
            logger.debug("商户[" + deviceId + "]数据库中无下次可用时间记录，可用");
            return true;
        }

        // 4. 将数据库值转换为毫秒时间戳
        nextAvailableTime = dbNextAllowTime.getTime();

        // 5. 同步到内存缓存（提高后续查询性能）
        nextAvailableTimeCache.put(deviceId, nextAvailableTime);

        // 6. 判断是否可用
        boolean available = currentTimeMillis >= nextAvailableTime;

        if (!available) {
            long waitSeconds = (nextAvailableTime - currentTimeMillis) / 1000;
            logger.debug("商户[" + deviceId + "]数据库查询，尚未释放，还需等待" + waitSeconds + "秒");
        } else {
            logger.debug("商户[" + deviceId + "]数据库查询，已释放，可用");
        }

        return available;
    }

    /**
     * 记录商户使用（选中后调用）
     *
     * 方案2实现：同时写入数据库和内存缓存
     * - 先写入数据库（确保数据持久化）
     * - 再写入内存缓存（提高查询性能）
     * - 两步操作在同一同步块内完成，保证一致性
     *
     * @param deviceId         商户设备ID
     * @param mccCode          MCC码
     * @param mccParam         MCC参数（包含leftIntervalSec和rightIntervalSec）
     * @param currentTimeMillis 当前时间戳(毫秒)
     * @return 随机生成的最小间隔时间(秒)
     */
    @Override
    public int recordMerchantUsage(String deviceId, String mccCode, MerchMccParamsBean mccParam, long currentTimeMillis) {
        Lock lock = deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 1. 生成随机最小间隔时间（使用正态分布）
            //    业务意图：随机化间隔时间避免多张卡同时抢夺同一商户
            int intervalSec = generateRandomInterval(mccParam.getLeftIntervalSec(), mccParam.getRightIntervalSec());

            // 2. 计算下次可用时间（当前时间 + 随机间隔）
            long nextAvailableTime = currentTimeMillis + (intervalSec * 1000L);
            Date nextAvailableDate = new Date(nextAvailableTime);

            // 3. 写入数据库（持久化，数据唯一来源）
            try {
                merchPoolService.updateNextAllowTime(deviceId, nextAvailableDate);
                logger.info("商户[" + deviceId + "]下次可用时间已写入数据库：" + nextAvailableDate);
            } catch (Exception e) {
                logger.error("商户[" + deviceId + "]写入数据库失败", e);
                // 数据库写入失败时，仍然继续更新内存缓存，保证基本功能可用
            }

            // 4. 写入内存缓存（提高查询性能）
            nextAvailableTimeCache.put(deviceId, nextAvailableTime);

            // 5. 记录使用（用于权重计算）
            List<UsageRecord> records = usageRecordsMap.computeIfAbsent(deviceId, k -> new ArrayList<>());
            records.add(new UsageRecord(currentTimeMillis, mccCode));

            logger.info("锁定商户[" + deviceId + "]的使用，MCC[" + mccCode + "], 随机间隔[" + intervalSec + "秒，下次可用时间：" +
                       nextAvailableDate);

            return intervalSec;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 释放商户（交易完成后调用）
     *
     * 说明：释放时不清除 nextAvailableTimeCache，
     * 因为需要等待最小间隔时间才能再次使用该商户。
     * 频率控制由数据库中的 next_allow_time 字段决定。
     *
     * @param deviceId         商户设备ID
     * @param updateTimeMillis 交易完成时间戳(毫秒)
     */
    @Override
    public void releaseMerchant(String deviceId, long updateTimeMillis) {
        Lock lock = deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 释放时不清除缓存，因为需要等待最小间隔时间
            // 频率控制由数据库中的 next_allow_time 字段决定
            logger.info("商户[" + deviceId + "]交易完成，释放时间：" + new Date(updateTimeMillis));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getMerchantWeight(String deviceId, long currentTimeMillis, int windowSec) {
        List<UsageRecord> records = usageRecordsMap.get(deviceId);
        if (records == null || records.isEmpty()) {
            return 0;  // 未使用过，权重为0（优先级最高）
        }

        Lock lock = deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 统计时间窗口内的使用次数
            long windowStartTime = currentTimeMillis - (windowSec * 1000L);
            long count = records.stream()
                    .filter(record -> record.timestamp >= windowStartTime)
                    .count();

            // 根据使用次数计算权重（使用次数越多，权重越高）
            // 权重计算公式：weight = min(count * 10, 100)
            int weight = (int) Math.min(count * 10, 100);

            logger.debug("商户[" + deviceId + "]在窗口[" + windowSec + "秒]内使用次数[" + count + "]，权重[" + weight + "]");

            return weight;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void rollbackMerchantUsage(String deviceId, long currentTimeMillis) {
        List<UsageRecord> records = usageRecordsMap.get(deviceId);
        if (records == null || records.isEmpty()) {
            logger.debug("商户[" + deviceId + "]无使用记录，无需回滚");
            return;
        }

        Lock lock = deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 找到最近的一条使用记录并移除
            // 业务意图：失败交易不应影响权重计算，但最小间隔时间锁定仍然保留
            // 这样既保证了公平性（商户不被误伤），又保留了风控能力（防止恶意刷单）
            if (!records.isEmpty()) {
                UsageRecord removed = records.remove(records.size() - 1);
                logger.info("回滚商户[" + deviceId + "]使用记录，时间：" + new Date(removed.timestamp) +
                           "，MCC[" + removed.mccCode + "]，剩余记录数：" + records.size());
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void cleanExpiredData() {
        long currentTimeMillis = System.currentTimeMillis();
        long maxRetentionMillis = 24 * 60 * 60 * 1000L;  // 保留24小时

        logger.info("开始清理过期数据...");
        int cleanedDeviceCount = 0;
        int cleanedRecordCount = 0;

        for (Map.Entry<String, List<UsageRecord>> entry : usageRecordsMap.entrySet()) {
            String deviceId = entry.getKey();
            List<UsageRecord> records = entry.getValue();

            Lock lock = deviceLocks.computeIfAbsent(deviceId, k -> new ReentrantLock());
            lock.lock();
            try {
                // 移除过期记录
                int beforeSize = records.size();
                records.removeIf(record -> (currentTimeMillis - record.timestamp) > maxRetentionMillis);
                int afterSize = records.size();
                cleanedRecordCount += (beforeSize - afterSize);

                // 如果所有记录都过期了，移除该设备
                if (records.isEmpty()) {
                    usageRecordsMap.remove(deviceId);
                    nextAvailableTimeCache.remove(deviceId);
                    deviceLocks.remove(deviceId);
                    cleanedDeviceCount++;
                }
            } finally {
                lock.unlock();
            }
        }

        logger.info("清理完成，移除设备数[" + cleanedDeviceCount + "]，移除记录数[" + cleanedRecordCount + "]");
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
        // 均值：区间中点
        double mean = (leftSec + rightSec) / 2.0;
        // 标准差：使区间范围覆盖约99.7%的概率(3σ原则)
        double stdDev = (rightSec - leftSec) / 6.0;

        // 生成正态分布随机数
        double gaussian = random.nextGaussian();
        double result = mean + gaussian * stdDev;

        // 确保结果在区间内
        int intervalSec = (int) Math.round(result);
        intervalSec = Math.max(leftSec, Math.min(rightSec, intervalSec));

        return intervalSec;
    }

    /**
     * 获取当前缓存状态（用于调试）
     */
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("totalDevices", usageRecordsMap.size());
        status.put("totalRecords", usageRecordsMap.values().stream().mapToInt(List::size).sum());
        status.put("lockedDevices", nextAvailableTimeCache.size());
        return status;
    }
}
