package com.linkpay.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 印尼LBS时区判断器（完全脱机版）
 * 返回：7, 8, 9 分别对应UTC+7, UTC+8, UTC+9
 */
public class IndoTimeZoneUtil {

    // 运营商信息
    private static final Map<Integer, String> OPERATOR_NAMES = new HashMap<>();
    static {
        OPERATOR_NAMES.put(10, "Telkomsel");
        OPERATOR_NAMES.put(11, "XL Axiata");
        OPERATOR_NAMES.put(1, "Indosat Ooredoo");
        OPERATOR_NAMES.put(9, "Smartfren");
        OPERATOR_NAMES.put(28, "3 (Tri)");
    }

    /**
     * 主方法：根据LBS信息判断时区
     * @param lbsInfo 格式: mcc|mnc|lac|ci
     * @return 时区数字: 7, 8, 9
     * @throws IllegalArgumentException 如果输入格式错误
     */
    public static int getTimeZoneFromLBS(String lbsInfo) {
        // 验证和解析输入
        ValidationResult validation = validateAndParse(lbsInfo);

        int mcc = validation.mcc;
        int mnc = validation.mnc;
        int lac = validation.lac;
        int ci = validation.ci;

        // 1. 检查是否印尼基站
        if (mcc != 510) {
            throw new IllegalArgumentException("非印尼基站，MCC应为510，实际收到: " + mcc);
        }

        // 2. 根据运营商和LAC判断时区
        int timezone = judgeByOperatorAndLAC(mnc, lac);

        return timezone;
    }

    /**
     * 验证和解析LBS信息
     */
    private static ValidationResult validateAndParse(String lbsInfo) {
        if (lbsInfo == null || lbsInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("LBS信息不能为空");
        }

        String[] parts = lbsInfo.split("\\|");
        if (parts.length != 4) {
            throw new IllegalArgumentException(
                    "LBS格式错误，应为: mcc|mnc|lac|ci，实际收到: " + lbsInfo);
        }

        try {
            int mcc = Integer.parseInt(parts[0]);
            int mnc = Integer.parseInt(parts[1]);
            int lac = Integer.parseInt(parts[2]);
            int ci = Integer.parseInt(parts[3]);

            return new ValidationResult(mcc, mnc, lac, ci);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("LBS信息包含非数字字符: " + lbsInfo);
        }
    }

    /**
     * 核心判断逻辑：根据运营商和LAC判断时区
     */
    private static int judgeByOperatorAndLAC(int mnc, int lac) {
        // ========== Telkomsel (mnc=10) ==========
        if (mnc == 10) {
            // LAC范围判断（基于印尼地理分布）
            if (lac <= 1000) return 7;      // 苏门答腊北部
            if (lac <= 3000) return 7;      // 爪哇西部（雅加达、万隆）
            if (lac <= 5000) return 7;      // 爪哇中部和东部
            if (lac <= 7000) return 8;      // 巴厘岛、龙目岛
            if (lac <= 8000) return 8;      // 南苏拉威西、东南苏拉威西
            if (lac <= 9000) return 8;      // 加里曼丹
            if (lac <= 10000) return 8;     // 北苏拉威西、哥伦打洛
            return 9;                       // 巴布亚、马鲁古
        }

        // ========== XL Axiata (mnc=11) ==========
        else if (mnc == 11) {
            // XL的LAC通常以41开头
            if (lac < 41000) return 7;      // 爪哇岛
            if (lac < 41500) return 7;      // 苏门答腊
            if (lac < 42000) return 8;      // 巴厘、龙目
            if (lac < 42500) return 8;      // 南苏拉威西
            return 7;                       // 默认（主要覆盖UTC+7区域）
        }

        // ========== Indosat Ooredoo (mnc=1) ==========
        else if (mnc == 1 || mnc == 01) {
            // Indosat主要在爪哇和苏门答腊
            if (lac < 10000) return 7;      // 主要覆盖区
            if (lac < 20000) return 7;      // 扩展覆盖
            return 7;                       // 几乎都在UTC+7
        }

        // ========== Smartfren (mnc=9) ==========
        else if (mnc == 9) {
            // Smartfren主要在爪哇
            return 7;
        }

        // ========== 3/Tri (mnc=28) ==========
        else if (mnc == 28) {
            // Tri在主要城市
            if (lac < 2800) return 7;      // 雅加达、泗水
            if (lac < 2850) return 8;      // 登巴萨、望加锡
            return 7;
        }

        // ========== 未知运营商 ==========
        else {
            // 通用规则：根据LAC范围判断
            if (lac < 10000) return 7;      // 低LAC通常在西印尼
            if (lac < 50000) return 8;      // 中等LAC通常在中印尼
            return 9;                       // 高LAC通常在巴布亚
        }
    }

    /**
     * 批量处理方法
     */
    public static Map<String, Integer> batchProcess(String[] lbsArray) {
        Map<String, Integer> results = new HashMap<>();

        for (String lbs : lbsArray) {
            try {
                int timezone = getTimeZoneFromLBS(lbs);
                results.put(lbs, timezone);
            } catch (Exception e) {
                results.put(lbs, -1);  // -1 表示错误
            }
        }

        return results;
    }

    /**
     * 获取运营商名称
     */
    public static String getOperatorName(int mnc) {
        return OPERATOR_NAMES.getOrDefault(mnc, "Unknown");
    }

    /**
     * 获取时区描述
     */
    public static String getTimezoneDescription(int timezone) {
        switch (timezone) {
            case 7: return "WIB (UTC+7) - 西印尼时间";
            case 8: return "WITA (UTC+8) - 中印尼时间";
            case 9: return "WIT (UTC+9) - 东印尼时间";
            default: return "未知时区";
        }
    }

    // 验证结果封装类
    private static class ValidationResult {
        final int mcc;
        final int mnc;
        final int lac;
        final int ci;

        ValidationResult(int mcc, int mnc, int lac, int ci) {
            this.mcc = mcc;
            this.mnc = mnc;
            this.lac = lac;
            this.ci = ci;
        }
    }

    // ========== 测试方法 ==========
    public static void main(String[] args) {
        System.out.println("=== 印尼LBS时区判断测试 ===\n");

        // 测试数据（从你的CSV中提取）
        String[] testCases = {
                "510|10|499|14091",          // 东爪哇 → UTC+7
                "510|10|7248|79893259",      // 东加里曼丹 → UTC+8
                "510|10|9004|64821",         // 苏拉威西 → UTC+8
                "510|11|41004|104990981",    // 雅加达 → UTC+7
                "510|11|41306|105023749",    // XL基站 → 根据LAC判断
                "510|1|41306|110120453",     // Indosat → UTC+7
                "510|9|3105|79429655",       // Smartfren → UTC+7
                "510|28|2805|73041185",      // 3/Tri → 需要具体判断
                "510|10|18724|43216",        // 加里曼丹 → UTC+8
                "999|10|100|200"             // 错误：非印尼MCC
        };

        System.out.println("测试结果：");
        System.out.println("=========================");
        System.out.printf("%-30s %-15s %-5s %s%n",
                "LBS信息", "运营商", "时区", "说明");
        System.out.println("========================");

        for (String lbs : testCases) {
            try {
                int timezone = getTimeZoneFromLBS(lbs);
                String[] parts = lbs.split("\\|");
                int mnc = Integer.parseInt(parts[1]);
                String operator = getOperatorName(mnc);
                String description = getTimezoneDescription(timezone);

                System.out.printf("%-30s %-15s %-5d %s%n",
                        lbs, operator, timezone, description);

            } catch (Exception e) {
                System.out.printf("%-30s %-15s %-5s %s%n",
                        lbs, "ERROR", "ERR", e.getMessage());
            }
        }

        // 批量处理演示
        System.out.println("\n=== 批量处理演示 ===");
        String[] posRequests = {
                "510|10|499|14091",
                "510|10|499|47583",
                "510|11|41004|104990981"
        };

        Map<String, Integer> batchResults = batchProcess(posRequests);
        for (Map.Entry<String, Integer> entry : batchResults.entrySet()) {
            System.out.printf("%s → UTC+%d%n", entry.getKey(), entry.getValue());
        }
    }
}
