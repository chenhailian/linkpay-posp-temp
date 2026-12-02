package com.linkpay.merchpool.frequency;

import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.bean.MerchPoolBean;

import java.util.List;

/**
 * 商户池频率控制管理器接口
 * 用于控制同一商户在短时间内被不同卡号使用的频率
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2026-03-12
 */
public interface MerchFrequencyManager {

    /**
     * 检查商户是否可用（是否已释放且满足最小间隔时间）
     *
     * @param deviceId 商户设备ID
     * @param merch 商户池Bean（包含lastHitEndTime等信息）
     * @param mccParam MCC参数（包含leftIntervalSec和rightIntervalSec）
     * @param currentTimeMillis 当前时间戳(毫秒)
     * @return true-可用，false-不可用
     */
    boolean isMerchantAvailable(String deviceId, MerchPoolBean merch, MerchMccParamsBean mccParam, long currentTimeMillis);

    /**
     * 记录商户使用（选中后调用）
     *
     * @param deviceId 商户设备ID
     * @param mccCode MCC码
     * @param mccParam MCC参数（包含leftIntervalSec和rightIntervalSec）
     * @param currentTimeMillis 当前时间戳(毫秒)
     * @return 随机生成的最小间隔时间(秒)
     */
    int recordMerchantUsage(String deviceId, String mccCode, MerchMccParamsBean mccParam, long currentTimeMillis);

    /**
     * 释放商户（交易完成后调用）
     *
     * @param deviceId 商户设备ID
     * @param updateTimeMillis 交易完成时间戳(毫秒)
     */
    void releaseMerchant(String deviceId, long updateTimeMillis);

    /**
     * 获取商户权重（根据一段时间内的使用频率计算）
     * 权重越高，被选中概率越低
     *
     * @param deviceId 商户设备ID
     * @param currentTimeMillis 当前时间戳(毫秒)
     * @param windowSec 时间窗口(秒)
     * @return 权重值(0-100)
     */
    int getMerchantWeight(String deviceId, long currentTimeMillis, int windowSec);

    /**
     * 回滚商户使用记录（交易失败时调用）
     * 仅移除使用记录，不影响最小间隔时间锁定
     * 用于保守方案：失败交易不影响权重计算
     *
     * @param deviceId 商户设备ID
     * @param currentTimeMillis 当前时间戳(毫秒)
     */
    void rollbackMerchantUsage(String deviceId, long currentTimeMillis);

    /**
     * 清理过期数据
     */
    void cleanExpiredData();
}
