package com.linkpay.framework.util;
import org.jpos.tlv.TLVList;
import org.jpos.tlv.TLVMsg;
import org.jpos.iso.ISOUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * TLV工具类 - 静态方法版本，用于解析ISO8583 55域IC卡数据
 * 兼容JPOS 2.1.4版本
 */
public class TlvUtil {

    // 使用ThreadLocal存储每个线程的TLV数据，保证线程安全
    private static final ThreadLocal<Map<String, TLVMsg>> tlvMapThreadLocal =
            ThreadLocal.withInitial(HashMap::new);
    private static final ThreadLocal<String> originalTlvStringThreadLocal = new ThreadLocal<>();

    /**
     * 私有构造函数，防止实例化
     */
    private TlvUtil() {
        throw new UnsupportedOperationException("TlvUtil是工具类，不能实例化");
    }

    /**
     * 解析TLV字符串
     * @param tlvString TLV格式的字符串（十六进制）
     * @return 解析是否成功
     */
    public static boolean unpackTlv(String tlvString) {
        try {
            // 保存原始TLV字符串到ThreadLocal
            originalTlvStringThreadLocal.set(tlvString);

            // 清空之前的TLV数据
            Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
            tlvMap.clear();

            // 将十六进制字符串转换为字节数组
            byte[] tlvData = ISOUtil.hex2byte(tlvString);

            // 创建TLV列表并解析
            TLVList tlvList = new TLVList();
            tlvList.unpack(tlvData);

            // 在JPOS 2.1.4中，使用size()和get()方法遍历TLV
            int size = tlvList.getTags().size();
            for (int i = 0; i < size; i++) {
                TLVMsg tlv = tlvList.getTags().get(i);
                if (tlv != null) {
                    String tag = String.format("%X", tlv.getTag()).toUpperCase();
                    //System.out.println("tag = " + tag);
                    tlvMap.put(tag, tlv);
                }
            }

            System.out.println("TLV解析成功，共解析出 " + tlvMap.size() + " 个标签");
            return true;

        } catch (Exception e) {
            System.err.println("TLV解析失败: " + e.getMessage());
            e.printStackTrace();
            // 解析失败时清理数据
            clearCurrentData();
            return false;
        }
    }

    /**
     * 解析TLV字节数组
     * @param tlvData TLV字节数组
     * @return 解析是否成功
     */
    public static boolean unpackTlv(byte[] tlvData) {
        try {
            String tlvString = ISOUtil.hexString(tlvData);
            return unpackTlv(tlvString);
        } catch (Exception e) {
            System.err.println("TLV解析失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 获取指定标签的TLV值（十六进制字符串格式）
     * @param tag 标签（十六进制字符串，如 "9A", "9F02"）
     * @return 标签对应的值（十六进制字符串），如果不存在返回null
     */
    public static String getTlvValue(String tag) {
        if (tag == null || tag.isEmpty()) {
            return null;
        }

        // 统一转换为大写并补齐4位
        // tag = formatTag(tag);

        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        TLVMsg tlv = tlvMap.get(tag);
        if (tlv != null) {
            byte[] valueBytes = tlv.getValue();
            return ISOUtil.hexString(valueBytes).toUpperCase();
        }

        return null;
    }

    /**
     * 获取指定标签的TLV值（字节数组格式）
     * @param tag 标签（十六进制字符串）
     * @return 标签对应的值（字节数组），如果不存在返回null
     */
    public static byte[] getTlvValueBytes(String tag) {
        if (tag == null || tag.isEmpty()) {
            return null;
        }

        tag = formatTag(tag);
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        TLVMsg tlv = tlvMap.get(tag);
        return tlv != null ? tlv.getValue() : null;
    }

    /**
     * 获取指定标签的TLV值（ASCII字符串格式）
     * @param tag 标签（十六进制字符串）
     * @return 标签对应的值（ASCII字符串），如果不存在返回null
     */
    public static String getTlvValueAsString(String tag) {
        byte[] valueBytes = getTlvValueBytes(tag);
        if (valueBytes != null) {
            return new String(valueBytes);
        }
        return null;
    }

    /**
     * 获取指定标签的TLV值（整数格式）
     * @param tag 标签（十六进制字符串）
     * @return 标签对应的整数值，如果不存在返回null
     */
    public static Integer getTlvValueAsInt(String tag) {
        String hexValue = getTlvValue(tag);
        if (hexValue != null && !hexValue.isEmpty()) {
            try {
                return Integer.parseInt(hexValue, 16);
            } catch (NumberFormatException e) {
                System.err.println("无法将标签 " + tag + " 的值转换为整数: " + hexValue);
            }
        }
        return null;
    }

    /**
     * 检查是否包含指定标签
     * @param tag 标签（十六进制字符串）
     * @return 是否包含该标签
     */
    public static boolean containsTag(String tag) {
        if (tag == null) {
            return false;
        }
        tag = formatTag(tag);
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        return tlvMap.containsKey(tag);
    }

    /**
     * 获取所有解析出的标签列表
     * @return 标签数组
     */
    public static String[] getAllTags() {
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        return tlvMap.keySet().toArray(new String[0]);
    }

    /**
     * 获取解析出的TLV数量
     * @return TLV数量
     */
    public static int getTlvCount() {
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        return tlvMap.size();
    }

    /**
     * 获取原始TLV字符串
     * @return 原始TLV字符串
     */
    public static String getOriginalTlvString() {
        return originalTlvStringThreadLocal.get();
    }

    /**
     * 打印所有TLV信息（用于调试）
     */
    public static void printAllTlv() {
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        String originalString = originalTlvStringThreadLocal.get();

        System.out.println("=== TLV解析结果 ===");
        System.out.println("原始数据: " + originalString);
        System.out.println("解析出 " + tlvMap.size() + " 个标签:");

        for (Map.Entry<String, TLVMsg> entry : tlvMap.entrySet()) {
            String tag = entry.getKey();
            TLVMsg tlv = entry.getValue();
            String valueHex = ISOUtil.hexString(tlv.getValue()).toUpperCase();
            System.out.println("Tag: " + tag +
                    " | Length: " + tlv.getValue().length +
                    " | Value: " + valueHex);
        }
    }

    /**
     * 清理当前线程的TLV数据
     */
    public static void clearCurrentData() {
        Map<String, TLVMsg> tlvMap = tlvMapThreadLocal.get();
        tlvMap.clear();
        originalTlvStringThreadLocal.remove();
    }

    /**
     * 格式化标签（统一为4位大写十六进制）
     * @param tag 原始标签
     * @return 格式化后的标签
     */
    private static String formatTag(String tag) {
        tag = tag.toUpperCase();
        try {
            // 根据标签长度决定补齐位数
            if (tag.length() <= 2) {
                return String.format("%02X", Integer.parseInt(tag, 16));
            } else {
                return String.format("%04X", Integer.parseInt(tag, 16));
            }
        } catch (NumberFormatException e) {
            // 如果解析失败，返回原始标签
            return tag;
        }
    }

    /**
     * 一次性解析TLV并返回所有数据的Map（简化用法）
     * @param tlvString TLV字符串
     * @return 标签到值的Map
     */
    public static Map<String, String> parseTlvToMap(String tlvString) {
        Map<String, String> result = new HashMap<>();
        if (unpackTlv(tlvString)) {
            String[] tags = getAllTags();
            for (String tag : tags) {
                result.put(tag, getTlvValue(tag));
            }
            clearCurrentData();
        }
        return result;
    }

    /**
     * 直接解析TLV字符串并获取指定标签的值（一次性用法）
     * @param tlvString TLV字符串
     * @param tag 要查询的标签
     * @return 标签对应的值
     */
    public static String getTlvValueDirect(String tlvString, String tag) {
        if (unpackTlv(tlvString)) {
            String value = getTlvValue(tag);
            clearCurrentData();
            return value;
        }
        return null;
    }

    /**
     * 使用find方法直接查找标签（替代方法）
     * @param tlvString TLV字符串
     * @param tag 要查找的标签
     * @return 标签对应的值，如果不存在返回null
     */
    public static String findTlvValue(String tlvString, String tag) {
        try {
            byte[] tlvData = ISOUtil.hex2byte(tlvString);
            TLVList tlvList = new TLVList();
            tlvList.unpack(tlvData);

            int tagInt = Integer.parseInt(tag, 16);
            TLVMsg tlv = tlvList.find(tagInt);

            if (tlv != null) {
                return ISOUtil.hexString(tlv.getValue()).toUpperCase();
            }
            return null;
        } catch (Exception e) {
            System.err.println("查找TLV标签失败: " + e.getMessage());
            return null;
        }
    }


    /**
     * 从55域IC卡数据中解析RID
     */
    public static String getEMVRID(String field55Data) {
        try {
            TlvUtil.unpackTlv(field55Data);

            // 卡片AID
            String aid = TlvUtil.getTlvValue("84").substring(0,10);
            if (aid != null) {
                return aid;
            }

            return " ";
        } finally {
            TlvUtil.clearCurrentData();
        }
    }




    /**
     * 从55域IC卡数据中解析持卡人姓名
     */
    public static String getCardholderNameFromField55(String field55Data) {
        try {
            TlvUtil.unpackTlv(field55Data);

            // 持卡人姓名的Tag是 5F20
            String nameHex = TlvUtil.getTlvValue("5F20");
            if (nameHex != null) {
                // 将十六进制转换为ASCII字符串
                return hexToAscii(nameHex);
            }

            return null;
        } finally {
            TlvUtil.clearCurrentData();
        }
    }

    private static String hexToAscii(String hexStr) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < hexStr.length(); i += 2) {
            String str = hexStr.substring(i, i + 2);
            output.append((char) Integer.parseInt(str, 16));
        }
        return output.toString().trim();
    }
}
