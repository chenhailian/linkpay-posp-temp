package com.linkpay.merchpool.frequency;

import com.linkpay.framework.util.Config;
import com.linkpay.merchpool.bean.MerchMccParamsBean;
import com.linkpay.merchpool.bean.MerchPoolBean;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * 商户池频率控制管理器工厂类
 * 根据配置自动创建对应的管理器实例
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2026-03-12
 */
public class MerchFrequencyManagerFactory {

    private static final Log logger = LogFactory.getLog(MerchFrequencyManagerFactory.class);

    /**
     * 单例实例
     */
    private static volatile MerchFrequencyManager instance;

    /**
     * 获取管理器实例（懒加载单例模式）
     * 采用双重检查锁定，线程安全且性能优
     *
     * @return 频率控制管理器实例
     */
    public static MerchFrequencyManager getInstance() {
        // 第一次检查，避免不必要的同步
        if (instance == null) {
            synchronized (MerchFrequencyManagerFactory.class) {
                // 第二次检查，确保只创建一次
                if (instance == null) {
                    instance = createInstance();

                    // 打印初始化成功日志（此时日志系统已就绪）
                    System.out.println("频率控制管理器初始化完成: " + instance.getClass().getSimpleName());
                }
            }
        }
        return instance;
    }

    /**
     * 创建管理器实例
     *
     * @return 频率控制管理器实例
     */
    private static MerchFrequencyManager createInstance() {
        // 检查是否启用频率控制
        if (!Config.isMerchPoolFrequencyControlEnabled()) {
            System.out.println("商户池频率控制未启用，创建空实现");
            return new NoOpMerchFrequencyManager();
        }

        // 根据缓存模式创建对应实例
        String cacheMode = Config.getMerchPoolFrequencyCacheMode();
        System.out.println("创建商户池频率控制管理器，缓存模式：" + cacheMode);

        if ("redis".equalsIgnoreCase(cacheMode)) {
            try {
                System.out.println("使用Redis模式创建频率控制管理器");
                return new RedisMerchFrequencyManager();
            } catch (Exception e) {
                System.out.println("创建Redis频率控制管理器失败，降级为本地缓存模式");
                return new LocalMerchFrequencyManager();
            }
        } else {
            System.out.println("使用本地缓存模式创建频率控制管理器");
            return new LocalMerchFrequencyManager();
        }
    }

    /**
     * 重置实例（用于配置变更后重新初始化）
     */
    public static synchronized void reset() {
        logger.info("重置频率控制管理器实例");
        instance = null;
    }

    /**
     * 空实现类（当频率控制未启用时使用）
     */
    private static class NoOpMerchFrequencyManager implements MerchFrequencyManager {

        @Override
        public boolean isMerchantAvailable(String deviceId,
                                          MerchPoolBean merch,
                                          MerchMccParamsBean mccParam,
                                          long currentTimeMillis) {
            return true;  // 始终返回可用
        }

        @Override
        public int recordMerchantUsage(String deviceId, String mccCode,
                                      MerchMccParamsBean mccParam,
                                      long currentTimeMillis) {
            return 0;  // 不记录
        }

        @Override
        public void releaseMerchant(String deviceId, long updateTimeMillis) {
            // 不做任何操作
        }

        @Override
        public int getMerchantWeight(String deviceId, long currentTimeMillis, int windowSec) {
            return 0;  // 始终返回0（最低权重）
        }

        @Override
        public void rollbackMerchantUsage(String deviceId, long currentTimeMillis) {
            // 不做任何操作
        }

        @Override
        public void cleanExpiredData() {
            // 不做任何操作
        }
    }
}
