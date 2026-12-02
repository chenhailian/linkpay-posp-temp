package com.linkpay.trans;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.RefundResponseEntity;
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.channel.response.VoidResponseEntity;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.framework.util.TlvUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.DateUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.util.TextUtils;
import org.checkerframework.checker.units.qual.N;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * ERS电子签购单系统交易记录处理器
 * 根据PAXVN-ERS PrivilegedAPI规范实现
 *
 * @project linkpay-posp
 * @author Richard CHAN
 */
public class ErsHandle {

    private static final Log logger = LogFactory.getLog(ErsHandle.class);

    private static final ParamService paramService = new ParamService(logger);

    /**
     * ERS是否启用
     */
    public static boolean chkErsEnable = Config.getBoolean("sync.ers.enable", false);

    public static int syncTransMode = Config.getInt("sync.trans.mode", 0);

    private static final String SYNC_ERS_URL = Config.getString("sync.ers.url");

    /**
     * 异步发送交易记录到ERS系统
     *
     * @param context 交易上下文
     * @param entity 响应实体
     * @param type 交易类型
     */
    public void sendErsRecord(Context context, ResponseEntity entity, Type type) {
        try {
            // 1. 从数据库参数表获取ERS配置
            String ersEnable = paramService.getStringByCode("ERS_ENABLE");
            if ("1".equals(ersEnable)) {
                logger.info("ERS enabled on POS side, skip from POSP");
                return;
            }
            String ersClientId = paramService.getStringByCode("ERS_CLIENT_ID");
            String ersClientSecret = paramService.getStringByCode("ERS_CLIENT_SECRET");

            // 2. 构建ERS请求URL

            // 3. 构建请求体
            JSONObject requestBody = buildErsRequestBody(context, entity, type);
            String jsonBody = requestBody.toJSONString();
           // logger.info("ERS Request Data: " + jsonBody);

            // 4. 计算签名
            String signature = calculateSignature(jsonBody, ersClientSecret);
           // logger.info("ERS X-Signature: " + signature);

            // 5. 构建HTTP请求头
            Map<String, String> headers = new HashMap<String, String>();
            headers.put("Content-Type", "application/json;charset=UTF-8");
            headers.put("X-Client-ID", ersClientId);
            headers.put("X-Signature", signature);

            // 6. 同步或异步发送数据（带重试机制）
            YzyuePost.asyncSendWithRetry(logger, SYNC_ERS_URL, headers, jsonBody, StandardCharsets.UTF_8, syncTransMode);
        } catch (Exception e) {
            logger.error("Send ERS transaction record failed", e);
        }
    }

    /**
     * 构建ERS请求体
     * 根据ERS API规范构建Add Transaction请求
     *
     * @param context 交易上下文
     * @param entity 响应实体
     * @param type 交易类型
     * @return ERS请求体JSON对象
     */
    private JSONObject buildErsRequestBody(Context context, ResponseEntity entity, Type type) throws SQLException {
        BankTransBean transData = ContextUtil.getTrans(context);
        TermInfoBean termInfo = ContextUtil.getPlatformTerm(context);
        ISOMsg pos = ContextUtil.getPosRequestMsg(context);
        // 从entity中提取通用数据
        String channelDate;
        String channelTime;
        String cardNo;
        int cardType;
        String cardholderName;
        String batchNo;
        String invoiceNo;
        String refNo;
        String authNo;
        String printMerchantName;
        String printMerchantAddress1;
        String printMerchantAddress2;
        String bMerchNo;
        String bTermNo;

        // 根据实体类型提取数据

        //channelTime = DateUtils.hhmmss(transData.getTransTime()); // DateUtils.hhmmssToHhMmSs(voidEntity.getHostTime());

        if (entity instanceof VoidResponseEntity) {
            VoidResponseEntity voidEntity = (VoidResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyymmdd(voidEntity.getHostDate());
            channelTime = voidEntity.getHostTime();
            cardNo = voidEntity.getCardNo();
            cardType = voidEntity.getCardType();
            cardholderName = voidEntity.getCardholderName();
            batchNo = voidEntity.getBatchNo();
            invoiceNo = voidEntity.getInvoiceNo();
            refNo = voidEntity.getRefNo();
            authNo = voidEntity.getAuthNo();
            printMerchantName = voidEntity.getPrintMerchantName();
            printMerchantAddress1 = voidEntity.getPrintMerchantAddress1();
            printMerchantAddress2 = voidEntity.getPrintMerchantAddress2();
            bMerchNo = voidEntity.getMid();
            bTermNo = voidEntity.getTid();
        } else if (entity instanceof SaleResponseEntity) {
            SaleResponseEntity saleEntity = (SaleResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyymmdd(saleEntity.getHostDate());
            channelTime = saleEntity.getHostTime();
            cardNo = saleEntity.getCardNo();
            cardType = saleEntity.getCardType();
            cardholderName = saleEntity.getCardholderName();
            batchNo = saleEntity.getBatchNo();
            invoiceNo = saleEntity.getInvoiceNo();
            refNo = saleEntity.getRefNo();
            authNo = saleEntity.getAuthNo();
            printMerchantName = saleEntity.getPrintMerchantName();
            printMerchantAddress1 = saleEntity.getPrintMerchantAddress1();
            printMerchantAddress2 = saleEntity.getPrintMerchantAddress2();
            bMerchNo = saleEntity.getMid();
            bTermNo = saleEntity.getTid();
        } else if (entity instanceof RefundResponseEntity) {
            RefundResponseEntity refundEntity = (RefundResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyymmdd(refundEntity.getHostDate());
            channelTime = refundEntity.getHostTime();
            cardNo = refundEntity.getCardNo();
            cardType = refundEntity.getCardType();
            cardholderName = refundEntity.getCardholderName();
            batchNo = refundEntity.getBatchNo();
            invoiceNo = refundEntity.getInvoiceNo();
            refNo = refundEntity.getRefNo();
            authNo = refundEntity.getAuthNo();
            printMerchantName = refundEntity.getPrintMerchantName();
            printMerchantAddress1 = refundEntity.getPrintMerchantAddress1();
            printMerchantAddress2 = refundEntity.getPrintMerchantAddress2();
            bMerchNo = refundEntity.getMid();
            bTermNo = refundEntity.getTid();
        } else {
            throw new IllegalArgumentException("Unsupported entity type: " + entity.getClass().getName());
        }


        String currencySymbol = paramService.getStringByCode("POSP_CURRENCY_SYMBOL");
        String decimalMode = paramService.getStringByCode("POSP_DECIMAL_MODE");
        String country = paramService.getStringByCode("POSP_COUNTRY_CODE");

        String displayAmount = formatAmountDisplay(transData.getAmount(), decimalMode);
        String totalAmount = displayAmount.replaceAll("\\.", "").replaceAll(",", "");
        JSONObject body = new JSONObject();
        // 基本必填字段
        body.put("templateCode", 0);
        body.put("merchantNo", bMerchNo);
        body.put("terminalNo", bTermNo);
        body.put("transName", type.getName());
        body.put("dateTime", channelDate + channelTime); // yyyyMMddHHmmss
        body.put("invoiceNo", invoiceNo);
        body.put("batchNo", batchNo);
        body.put("currencyName", getCurrencyCode(country));
        body.put("totalAmount", totalAmount);
        body.put("needSign", true);
        Map<String, String> posField51 = ContextUtil.getPosField51(context);
        if(posField51.containsKey("DF11")){
            body.put("appVersion", posField51.get("DF11"));;// 硬件序列号密文数据
        }else{
            body.put("appVersion", "********");
        }
        if(posField51.containsKey("DF10")){
            body.put("model", posField51.get("DF10"));// 硬件序列号密文数据
        }else{
            body.put("model", "POS");
        }
//
//        if(!StrUtil.isEmpty(termInfo.getModelCode())){
//            body.put("model", termInfo.getModelCode());
//        }else{
//            body.put("model", "MiniPOS");
//        }
        body.put("sn", termInfo.getSerialno());

        // 可选字段
        if (!StrUtil.isEmpty(cardNo)) {
            body.put("cardNo", cardNo);
        }
        if (!StrUtil.isEmpty(cardholderName)) {
            body.put("cardholderName", cardholderName);
        }
        if (!StrUtil.isEmpty(authNo)) {
            body.put("approvalCode", authNo);
        }
        if (!StrUtil.isEmpty(refNo)) {
            body.put("referNo", refNo);
        }
        if (!StrUtil.isEmpty(printMerchantName)) {
            body.put("merchantName", printMerchantName);
        }
        if (!StrUtil.isEmpty(printMerchantAddress1)) {
            body.put("localAddress1", printMerchantAddress1);
        }
        if (!StrUtil.isEmpty(printMerchantAddress2)) {
            body.put("localAddress2", printMerchantAddress2);
        }

        // 卡类型映射（内部卡类型 -> ERS卡类型字符串）
        boolean isTlvCorrect = false;
        if(pos.hasField(55)){
            isTlvCorrect = TlvUtil.unpackTlv(pos.getString(55));
            if(isTlvCorrect){
                String aid = TlvUtil.getTlvValue("84");
                if(!StrUtil.isEmpty(aid)){
                    String cardTypeStr = mapCardType(aid);
                    if (!StrUtil.isEmpty(cardTypeStr)) {
                        body.put("cardType", cardTypeStr);
                    }
                }
                // 有效期
                String expDate = TlvUtil.getTlvValue("5F24");
                if(!StrUtil.isEmpty(expDate)){
                    expDate = expDate.substring(0, 4);
                    expDate = expDate.substring(2) + "/" + expDate.substring(0, 2);// 将yyMM转换成MMyy
                    body.put("expDate", expDate);
                }
            }
        }else{

        }

        // 输入方式映射
        String entryMode = mapInputMode(pos.getString(22));
        if (!StrUtil.isEmpty(entryMode)) {
            body.put("entryMode", entryMode);
        }
        // extend字段
        JSONObject extend = new JSONObject();
        // amounts数组
        JSONArray amounts = new JSONArray();
        JSONObject amountLine = new JSONObject();
        amountLine.put("label", "TOTAL");
        logger.info("transAmount = " + transData.getAmount());
        logger.info("transAmount = " + displayAmount);
        amountLine.put("value", currencySymbol + " " + displayAmount);
        amounts.add(amountLine);
        extend.put("amounts", amounts);

        if(pos.hasField(55)){
            if(isTlvCorrect){
                JSONObject emv = new JSONObject();
                String appLabel = TlvUtil.getTlvValueAsString("50");
                if(!StrUtil.isEmpty(appLabel)){
                    emv.put("app", appLabel);
                }else{
                    emv.put("app", " ");
                }
                String aid = TlvUtil.getTlvValue("84");
                if(!StrUtil.isEmpty(aid)){
                    emv.put("aid", aid);
                }
                String tvr = TlvUtil.getTlvValue("95");
                if(!StrUtil.isEmpty(tvr)){
                    emv.put("tvr", tvr);
                }
                String tsi = TlvUtil.getTlvValue("9B");
                if(!StrUtil.isEmpty(tsi)){
                    emv.put("tsi", tsi);
                }
                String arqc = TlvUtil.getTlvValue("9F26");
                if(!StrUtil.isEmpty(arqc)){
                    emv.put("arqc", arqc);
                }
                extend.put("emv", emv);
            }

        }
        body.put("extend", extend);


        return body;
    }

    /**
     * 计算ERS请求签名
     * 签名串格式: Body\nClientSecret\n
     * 签名算法: SHA-256
     *
     * @param body 请求体JSON字符串
     * @param clientSecret 客户端密钥
     * @return 签名值的十六进制大写字符串
     */
    private String calculateSignature(String body, String clientSecret) {
        try {
            // 构建签名串: Body\nClientSecret\n
            String signString = body + "\n" + clientSecret + "\n";
//            logger.info("ERS Signature String: " + signString);

            // SHA-256计算
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(signString.getBytes(StandardCharsets.UTF_8));

            // 转十六进制大写
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString().toUpperCase();
        } catch (Exception e) {
            logger.error("Calculate ERS signature failed", e);
            return "";
        }
    }

    /**
     * 内部卡类型映射到ERS卡类型字符串
     * 通过55域EMV数据中的AID判断卡类型
     *
     * @param aid AID十六进制字符串
     * @return ERS卡类型字符串
     */
    private String mapCardType(String aid) {
        try {
            return getCardTypeByAid(aid);
        } catch (Exception e) {
            logger.warn("Failed to map card type from field55, fallback to empty", e);
            return "";
        }
    }

    /**
     * 输入方式映射到ERS entryMode
     * 01-手工(M) 02-磁条刷卡(S),  05-芯片插卡(C), 07-芯片挥卡(CLS)
     *
     * @param inputType 内部输入方式代码
     * @return ERS entryMode字符串
     */
    private String mapInputMode(String inputType) {
        switch (inputType.charAt(1)) {
            case '1':
                return "(M)";  // Swipe
            case '2':
                return "(S)";  // Swipe
            case '5':
                return "(C)";  // Insert (IC卡插卡)
            case '7':
                return "(CLS)"; // Contactless (IC卡挥卡)
            default:
                return " ";
        }
    }

    /**
     * 根据卡片 AID 判断卡片类型
     * @param aid 卡片 AID（十六进制字符串，大小写不敏感）
     * @return 卡片类型：VIS, CUP, MCC, JCB, AMX, DCC 或 UNKNOWN
     */
    public static String getCardTypeByAid(String aid) {
        if (aid == null || aid.trim().isEmpty()) {
            return " ";
        }

        // 统一转为大写，便于前缀匹配
        String normalized = aid.trim().toUpperCase();

        // 常见支付卡组织的 AID 前缀映射
        // VIS - Visa 系列（如 A000000003 开头）
        if (normalized.startsWith("A000000003")) {
            return "VIS";
        }
        // CUP - 银联（如 A000000333 开头）
        if (normalized.startsWith("A000000333")) {
            return "CUP";
        }
        // MCC - Mastercard（常见前缀 A000000004 或 A000000005）
        if (normalized.startsWith("A000000004") || normalized.startsWith("A000000005")) {
            return "MCC";
        }
        // JCB - JCB 卡（典型前缀 A000000065）
        if (normalized.startsWith("A000000065")) {
            return "JCB";
        }
        // AMX - American Express（典型前缀 A000000025）
        if (normalized.startsWith("A000000025")) {
            return "AMX";
        }
        // DCC - Discover Card（常用前缀 A000000152 或 A000000324）
        if (normalized.startsWith("A000000152") || normalized.startsWith("A000000324")) {
            return "DCC";
        }

        // 无法识别
        return " ";
    }

    /**
     * 根据国家代码获取对应的货币代码
     * @param countryCode 国家代码（大写，如 CN, US, ID, TH, PH, VN, MY）
     * @return 货币代码（如 CNY, USD, IDR, THB, PHP, VND, MYR），若输入无效则返回 null 或抛出异常
     */
    public static String getCurrencyCode(String countryCode) {
        if (countryCode == null || countryCode.isEmpty()) {
            return "IDR"; // 或 throw new IllegalArgumentException("国家代码不能为空");
        }

        switch (countryCode.toUpperCase()) {
            case "CN":
                return "CNY";
            case "US":
                return "USD";
            case "ID":
                return "IDR";
            case "TH":
                return "THB";
            case "PH":
                return "PHP";
            case "VN":
                return "VND";
            case "MY":
                return "MYR";
            default:
                return "IDR"; // 或 throw new IllegalArgumentException("不支持的国家代码: " + countryCode);
        }
    }

    /**
     * 格式化金额为ERS totalAmount字段（纯数字字符串，无小数点无逗号）
     * 传入金额统一为带分的整数（最小单位），decimalMode只影响显示，totalAmount始终传原始值
     *
     * @param amount 带分的金额（如10050表示100.50元或10050元）
     * @param decimalMode 小数模式（0=无小数，2=2位小数）
     * @return 不带小数点的整数字符串
     */
    private String formatAmount(BigDecimal amount, String decimalMode) {
        if (amount == null) {
            return "0";
        }
        return amount.toBigInteger().toString();
    }

    /**
     * 格式化金额用于显示（带逗号分隔符）
     * 传入金额统一为带分的整数（最小单位），根据decimalMode插入小数点
     * decimalMode=0 表示无小数（如IDR、VND），10050 → "10,050"
     * decimalMode=2 表示2位小数（如CNY、USD），10050 → "100.50"
     *
     * @param amount 带分的金额（如10050表示100.50元或10050元）
     * @param decimalMode 小数模式（0=无小数，2=2位小数）
     * @return 带逗号分隔符的显示金额
     */
    private String formatAmountDisplay(BigDecimal amount, String decimalMode) {
        if (amount == null) {
            return "0";
        }
        if ("0".equals(decimalMode)) {
            // 无小数，整数部分加逗号（四舍五入取整）
            return String.format("%,d", amount.setScale(0, BigDecimal.ROUND_HALF_UP).toBigInteger());
        } else {
            // 有小数位，直接格式化，保留指定小数位数
            int scale = "2".equals(decimalMode) ? 2 : Integer.parseInt(decimalMode);

            // 保留 scale 位小数，四舍五入
            BigDecimal scaled = amount.setScale(scale, BigDecimal.ROUND_HALF_UP);

            // 格式化显示：整数部分加逗号
            String plain = scaled.toPlainString();
            String[] parts = plain.split("\\.");
            StringBuilder sb = new StringBuilder();

            // 整数部分加逗号分隔
            String intPart = parts[0];
            int len = intPart.length();
            int count = 0;
            for (int i = len - 1; i >= 0; i--) {
                if (count > 0 && count % 3 == 0) {
                    sb.insert(0, ',');
                }
                sb.insert(0, intPart.charAt(i));
                count++;
            }

            // 添加小数部分
            if (parts.length > 1) {
                sb.append('.').append(parts[1]);
            } else {
                // 补零
                sb.append('.');
                for (int i = 0; i < scale; i++) {
                    sb.append('0');
                }
            }

            return sb.toString();
        }
    }

    public static void main(String[] args) {
        // 测试 formatAmountDisplay
        ErsHandle handle = new ErsHandle();

        System.out.println("===== formatAmountDisplay 测试（输入为带分整数） =====");
        // decimalMode=0（印尼IDR、越南VND，无小数）
        System.out.println("decimalMode=0:");
        System.out.println("  10050        -> " + handle.formatAmountDisplay(new BigDecimal("10050"), "0"));
        System.out.println("  318000       -> " + handle.formatAmountDisplay(new BigDecimal("318000"), "0"));
        System.out.println("  1234567890   -> " + handle.formatAmountDisplay(new BigDecimal("1234567890"), "0"));
        System.out.println("  0            -> " + handle.formatAmountDisplay(new BigDecimal("0"), "0"));

        // decimalMode=2（中国CNY、美国USD，2位小数）
        System.out.println("decimalMode=2:");
        System.out.println("  20000.01        -> " + handle.formatAmountDisplay(new BigDecimal("20000.01"), "2"));
        System.out.println("  318000       -> " + handle.formatAmountDisplay(new BigDecimal("318000"), "2"));
        System.out.println("  1234567890   -> " + handle.formatAmountDisplay(new BigDecimal("1234567890"), "2"));
        System.out.println("  1            -> " + handle.formatAmountDisplay(new BigDecimal("1"), "2"));

        System.out.println();
        System.out.println("===== formatAmount 测试（totalAmount字段，无小数点无逗号） =====");
        System.out.println("  10050        -> " + handle.formatAmount(new BigDecimal("10050"), "0"));
        System.out.println("  10050        -> " + handle.formatAmount(new BigDecimal("10050"), "2"));

        System.out.println();

        String field55 = "9F2608E96D5BA15FC89E9F9F2701809F10120110A00001220000000000000000000000FF9F370404DFD6C29F360200DC950508400888009A032605189B02E8009C01009F02060000031800005F2A020360820238009F1A0203609F03060000000000009F3303E068C89F34031E03009F3501219F1E085465726D696E616C8407A00000000410109F090200029F4104000000445F3401005F201A56454E4941574154492020202020202020202020202020202020";

        boolean result = TlvUtil.unpackTlv(field55);
        System.out.println("TLV解析结果: " + result);

        String app = TlvUtil.getTlvValue("50");
        System.out.println("50(App Label): " + app);

        String aid = TlvUtil.getTlvValue("84");
        System.out.println("84(AID): " + aid);
        System.out.println("CardType: " + getCardTypeByAid(aid));

        String tvr = TlvUtil.getTlvValue("95");
        System.out.println("95(TVR): " + tvr);

        String tsi = TlvUtil.getTlvValue("9B");
        System.out.println("9B(TSI): " + tsi);

        String arqc = TlvUtil.getTlvValue("9F26");
        System.out.println("9F26(ARQC): " + arqc);

        String expDate = TlvUtil.getTlvValue("5F24");
        System.out.println("5F24(ExpDate): " + expDate);
        if (!StrUtil.isEmpty(expDate)) {
            String formatted = expDate.substring(2) + "/" + expDate.substring(0, 2);
            System.out.println("ExpDate(MM/yy): " + formatted);
        }
    }
}
