package com.linkpay.trans;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.RefundResponseEntity;
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.channel.response.VoidResponseEntity;
import com.linkpay.type.Type;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.RSAUtil;
import com.linkpay.util.DateUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.transaction.Context;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class TransHandle {

    private static final Log logger = LogFactory.getLog(TransHandle.class);

    public static final String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDy+D+LN/Um5ZLy83g+2C5Yc4Zb" +
            "wijkLao71qUuptZi4be15a1r0JCgJ2t4I4js7f8RQL3XlON6tH12jQ5EbteHFEo0" +
            "QwRS/PwwzM+5/OT7doMILvIZvYJ/4t+gqUbDk96T3WD1bAP6ObiR+pz6LsNYodBO" +
            "o47MI8St2iqSj02G7QIDAQAB";

    public static boolean chkSyncEnable = Config.getBoolean("sync.trans.enable", false);
    public static int syncTransMode = Config.getInt("sync.trans.mode", 0);

    private static final String SYNC_TRANS_URL = Config.getString("sync.trans.url");


    /**
     * 异步发送交易记录（统一方法，支持所有交易类型）
     *
     * @param context 交易上下文
     * @param entity 响应实体（SaleResponseEntity 或 VoidResponseEntity）
     * @param type 交易类型
     * @throws Exception
     */
    public void sendTransRecord(Context context, ResponseEntity entity, Type type) throws Exception {
        // 1. 生成JSONObject String 的数据
        JSONObject transData = buildTransData(context, entity, type);
        String jsonData = transData.toJSONString();
        logger.info("Asyn Request Data: " + jsonData);

        // 2. 使用确定性加密方法，保证每次加密结果相同
        String encryptedData = RSAUtil.encryptAuto(jsonData, PUBLIC_KEY);

        // 3. 异步发送数据（带重试机制）
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("Content-Type", "application/json");

        JSONObject requestBody = new JSONObject();
        requestBody.put("data", encryptedData);

        YzyuePost.asyncSendWithRetry(logger, SYNC_TRANS_URL, headers, requestBody.toJSONString(), StandardCharsets.UTF_8, syncTransMode);

    }

    /**
     * 构建交易数据（统一方法，支持所有交易类型）
     *
     * @param context 交易上下文
     * @param entity 响应实体
     * @param type 交易类型
     * @return 交易数据JSON对象
     */
    private JSONObject buildTransData(Context context, ResponseEntity entity, Type type) {
        TxnContext txn = TxnContext.of(context);
        BankChannelBean channel = txn.channelInfo();
        BankTransBean transData = txn.trans();

        String channelDate;
        String channelTime;
        String cardNo;
        int cardType;
        String cardholderName;
        String batchNo;
        String invoiceNo;
        String refNo;
        String bMerchNo;
        String bTermNo;

        // 根据实体类型提取数据
        if (entity instanceof VoidResponseEntity) {
            VoidResponseEntity voidEntity = (VoidResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyyMmDd(voidEntity.getHostDate());
            channelTime = DateUtils.hhmmssToHhMmSs(voidEntity.getHostTime());
            cardNo = voidEntity.getCardNo();
            cardType = voidEntity.getCardType();
            cardholderName = voidEntity.getCardholderName();
            batchNo = voidEntity.getBatchNo();
            invoiceNo = voidEntity.getInvoiceNo();
            refNo = voidEntity.getRefNo();
            bMerchNo = voidEntity.getMid();
            bTermNo = voidEntity.getTid();
        } else if (entity instanceof SaleResponseEntity) {
            SaleResponseEntity saleEntity = (SaleResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyyMmDd(saleEntity.getHostDate());
            channelTime = DateUtils.hhmmssToHhMmSs(saleEntity.getHostTime());
            cardNo = saleEntity.getCardNo();
            cardType = saleEntity.getCardType();
            cardholderName = saleEntity.getCardholderName();
            batchNo = saleEntity.getBatchNo();
            invoiceNo = saleEntity.getInvoiceNo();
            refNo = saleEntity.getRefNo();
            bMerchNo = saleEntity.getMid();
            bTermNo = saleEntity.getTid();
        } else if (entity instanceof RefundResponseEntity) {
            RefundResponseEntity refundEntity = (RefundResponseEntity) entity;
            channelDate = DateUtils.mmddToYyyyMmDd(refundEntity.getHostDate());
            channelTime = DateUtils.hhmmssToHhMmSs(refundEntity.getHostTime());
            cardNo = refundEntity.getCardNo();
            cardType = refundEntity.getCardType();
            cardholderName = refundEntity.getCardholderName();
            batchNo = refundEntity.getBatchNo();
            invoiceNo = refundEntity.getInvoiceNo();
            refNo = refundEntity.getRefNo();
            bMerchNo = refundEntity.getMid();
            bTermNo = refundEntity.getTid();
        } else {
            throw new IllegalArgumentException("Unsupported entity type: " + entity.getClass().getName());
        }

        JSONObject data = new JSONObject();

        // 渠道信息
        data.put("channelCode", channel.getChannelCode());

        // 平台信息
        data.put("pMerchNo", transData.getMerchno());
        data.put("pTermNo", transData.getTermno());
        data.put("termSn", transData.getSerialno());

        // 交易信息
        data.put("amount", transData.getAmount());
        data.put("cardNo", cardNo);
        data.put("cardType", cardType);
        data.put("transType", TransTypeEnum.POS.getCode());
        data.put("payTime", channelDate + " " + channelTime);
        data.put("cardholderName", cardholderName);

        // 渠道响应信息
        data.put("orderNo", transData.getRefno());
        data.put("batchNo", batchNo);
        data.put("invoiceNo", invoiceNo);
        data.put("refNo", refNo);
        data.put("bMerchNo", bMerchNo);
        data.put("bTermNo", bTermNo);

        // 根据交易类型确定交易状态
        int transStatus = 1; // 默认成功
        if (type.isVoid()) {
            transStatus = 2; // 撤销
        } else if (type.isRefund()) {
            transStatus = 3; // 退货
        }
        data.put("transStatus", transStatus);

        return data;
    }

    /**
     * 构建交易数据（保留原方法以兼容消费交易）
     *
     * @param context 交易上下文
     * @param saleResponseEntity 销售响应实体
     * @return 交易数据JSON对象
     */
    private JSONObject buildTransData(Context context, SaleResponseEntity saleResponseEntity) {
        Type type = TxnContext.of(context).posMsgType();
        return buildTransData(context, (ResponseEntity) saleResponseEntity, type);
    }
}
