package com.linkpay.actor.response;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.service.BankChannelService;
import com.linkpay.bank.service.BankMerchService;
import com.linkpay.finance.service.BankService;
import com.linkpay.framework.util.I18nUtil;
import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.service.BankOrderService;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.framework.http.YzyuePost;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.term.service.TermInfoService;
import com.linkpay.util.ContextUtil;

import com.alibaba.fastjson.JSONObject;

/**
 * 查询交易地址
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午6:14:25
 */
public class AddressResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);
	/**
	 * 终端信息的业务处理层
	 */
	private TermInfoService termService = new TermInfoService(logger);

	/**
	 * 渠道信息的业务处理层
	 */
	private BankMerchService merchService = new BankMerchService(logger);

	/**
	 * 订单信息
	 */
	private BankOrderService orderService = new BankOrderService(logger);

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {

		boolean isSupportedStaticQr = false;
		TermInfoBean term = null;
		BankMerchBean merch = null;
		Map<String, String> param = ContextUtil.getPosField51(context);



		String qrPayUrl = paramService.getStringByCode("QRCODE_PAY_URL");
		String countryCode = paramService.getStringByCode("POSP_COUNTRY_CODE");
		String currencySymbol = paramService.getStringByCode("POSP_CURRENCY_SYMBOL");
		String decimalMode = paramService.getStringByCode("POSP_DECIMAL_MODE");

		String language = paramService.getStringByCode("POSP_LANGUAGE");
		String pospHostEnable = paramService.getStringByCode("POSP_HOST_ENABLE");
		String pospHostIp = paramService.getStringByCode("POSP_HOST_IP");
		String pospHostPort = paramService.getStringByCode("POSP_HOST_PORT");
		String pospForceOnlinePin = paramService.getStringByCode("POSP_FORCE_ONLINE_PIN");
		String pospTxnMinAmtLimit = paramService.getStringByCode("POSP_TXN_MIN_AMT_LIMIT");
		String pospTxnMaxCnt = paramService.getStringByCode("POSP_TXN_MAX_CNT");

		String pospTxnCapabilityKey = String.format("%s_%s", "POSP_TXN_CAPABILITY", countryCode);
		String pospTxnCapability = paramService.getStringByCode(pospTxnCapabilityKey);

		String pospTxnReversalCnt = paramService.getStringByCode("POSP_TXN_REVERSAL_CNT");
		String ersEnable = paramService.getStringByCode("ERS_ENABLE");
		String ersShowSignBoardEnable = paramService.getStringByCode("ERS_SHOW_SIGN_BOARD_ENABLE");
		String ersForceSignEnable = paramService.getStringByCode("ERS_FORCE_SIGN_ENABLE");
		String ersSSLEnable = paramService.getStringByCode("ERS_SSL_ENABLE");
		String ersIp = paramService.getStringByCode("ERS_IP");
		String ersPort = paramService.getStringByCode("ERS_PORT");
		String ersClientId = paramService.getStringByCode("ERS_CLIENT_ID");
		String ersClientSecret = paramService.getStringByCode("ERS_CLIENT_SECRET");
		String tmsHostEnable = paramService.getStringByCode("TMS_HOST_ENABLE");
		String tmsHostIp = paramService.getStringByCode("TMS_HOST_IP");
		String tmsHostPort = paramService.getStringByCode("TMS_HOST_PORT");

		String cdmEnable = paramService.getStringByCode("CDM_ENABLE");
		String cdmUrl = paramService.getStringByCode("CDM_URL");
		String cdmAppId = paramService.getStringByCode("CDM_APPID");
		String cdmAppKey = paramService.getStringByCode("CDM_APPKEY");

		String pospVoidPwdEnable = paramService.getStringByCode("POSP_VOID_PWD_ENABLE");
		String pospVoidPinEnable = paramService.getStringByCode("POSP_VOID_PIN_ENABLE");
		String pospVoidReadCardEnable = paramService.getStringByCode("POSP_VOID_READ_CARD_ENABLE");
		String pospVoidSignatureEnable = paramService.getStringByCode("POSP_VOID_SIGNATURE_ENABLE");

		String pospRefundPwdEnable = paramService.getStringByCode("POSP_REFUND_PWD_ENABLE");
		String pospRefundPinEnable = paramService.getStringByCode("POSP_REFUND_PIN_ENABLE");
		String pospRefundSignatureEnable = paramService.getStringByCode("POSP_REFUND_SIGNATURE_ENABLE");


//		param.put("DF05", qrPayUrl.trim());
//		param.put("DF04", "CardEasy|MID:000000000012345|A10");
//		param.put("DF05", "00020101021126670015COM.CASHLEZ.WWW011893600839015584376102153631468162722340303UKE51440014ID.CO.QRIS.WWW0215ID20265095255590303UKE5204739953033605802ID5908CardEasy6009Tangerang61051514762070703A016304341A");
//		param.put("DF06", "SATU QRIS UNTUK SEMUA");

//		param.put("DF04", "TEST DEV STC|NMID:ID6335650748675|A01");
//		param.put("DF05", "00020101021126560015ID.BAYARIND.WWW0118936008090000003790020437900303UKE51440014ID.CO.QRIS.WWW0215ID63356507486750303UKE5204653153033605802ID5912TEST DEV STC6009TANGERANG61051514762070703A01630450C6");
		param.put("DF06", "SATU QRIS UNTUK SEMUA");

		param.put("DF25", countryCode.trim());

		param.put("DF26", currencySymbol.trim());
		param.put("DF27", decimalMode.trim());
		param.put("DF28", language.trim());
		param.put("DF30", pospHostEnable.trim());
		if(pospHostEnable.equals("1"))
		{
			param.put("DF31", pospHostIp.trim());
			param.put("DF32", pospHostPort.trim());
		}
		param.put("DF33", pospForceOnlinePin.trim());
		param.put("DF34", pospTxnMinAmtLimit.replace(".", "").trim());
		param.put("DF35", pospTxnMaxCnt.trim());
		param.put("DF36", pospTxnCapability.trim());
		param.put("DF37", pospTxnReversalCnt.trim());
		param.put("DF40", ersEnable.trim());
		if(ersEnable.equals("1"))
		{
			param.put("DF41", ersShowSignBoardEnable.trim());
			param.put("DF42", ersForceSignEnable.trim());
			param.put("DF43", ersSSLEnable.trim());
			param.put("DF44", ersIp.trim());
			param.put("DF45", ersPort.trim());
			param.put("DF46", ersClientId.trim());
			param.put("DF47", ersClientSecret.trim());
		}

		param.put("DF50", tmsHostEnable.trim());
		if(tmsHostEnable.equals("1"))
		{
			param.put("DF51", tmsHostIp.trim());
			param.put("DF52", tmsHostPort.trim());
		}

		param.put("DF70", cdmEnable.trim());
		if(cdmEnable.equals("1"))
		{
			param.put("DF71", cdmUrl.trim());
			param.put("DF72", cdmAppId.trim());
			param.put("DF73", cdmAppKey.trim());
		}

		param.put("DF60", pospVoidPwdEnable.trim());
		param.put("DF61", pospVoidPinEnable.trim());
		param.put("DF62", pospVoidReadCardEnable.trim());
		param.put("DF63", pospVoidSignatureEnable.trim());
		param.put("DF65", pospRefundPwdEnable.trim());
		param.put("DF66", pospRefundPinEnable.trim());
		param.put("DF67", pospRefundSignatureEnable.trim());

		String serialno = param.get("DF01");
		List<TermInfoBean> termList = termService.getBySerialno(serialno);
		int termCount = termList.size();
		if (termCount == 1) {
			term = termList.get(0);
			/**  查找渠道商户信息  **/
			String merchno = term.getMerchno();
			String termno = term.getTermno();
			List<BankMerchBean> merchList = merchService.listByPlatformTermno(merchno, termno);
			int merchCount = merchList.size();
			if (merchCount == 1) {
				logger.info(" Find Static QRIS Merchant Information");
				merch = merchList.get(0);
				// 创建 JSONObject 对象
				if(!StrUtil.isEmpty(merch.getQrExtendJson())){
					// 将 JSON 字符串转为 JSONObject
					JSONObject obj = JSONObject.parseObject(merch.getQrExtendJson());
					// 获取字段值（若 key 不存在返回 null，建议使用 getString 或 getOrDefault）
					String qrCode = obj.getString("qrCode");
					if(!StrUtil.isEmpty(qrCode)){
						isSupportedStaticQr = true;
						param.put("DF05", qrCode);
					}
					String qrInfo = "";
					String merchName = obj.getString("merchName");
					if(!StrUtil.isEmpty(merchName)){
						qrInfo = merchName + '|';
					}
					String nmid = obj.getString("nmid");
					if(!StrUtil.isEmpty(nmid)){
						qrInfo += nmid + '|';
					}
					String tid = obj.getString("tid");
					if(!StrUtil.isEmpty(tid)){
						qrInfo += tid;
					}
					param.put("DF04", qrInfo);
				}
			}
		}
		String df36Data = enableStaticQRIS(pospTxnCapability, countryCode, isSupportedStaticQr);
		param.put("DF36", df36Data);
		logger.info("DF36:" + df36Data);

		response.set(51, posHandler.buildField51(param));

	}

	/**
	 * 从渠道去查询交易地址
	 *
	 * @param tusn
	 */
	private void query(String tusn) {
		String url = "http://yunpos.chinaebi.com/dyfplatform/app/pos/address/getAccessInfo";
		Map<String, String> body = new HashMap<String, String>();
		body.put("tusn", tusn);
		try {
			String response = YzyuePost.receiveBySend(logger, url, null, body, StandardCharsets.UTF_8);
			if (StrUtil.isEmpty(response)) {
				logger.error("交易地址查询为空");
			} else {
				JSONObject obj = JSONObject.parseObject(response);
				if (!"0".equals(obj.getString("code"))) {
					logger.error("交易地址查询失败:" + obj.getString("msg"));
				} else {
					JSONObject data = obj.getJSONObject("data");
					String ip = data.getString("ipOne");
					String port = data.getString("protOne");
					logger.info("交易地址查询成功。[]=>[" + ip + ":" + port + "]");
				}
			}
		} catch (Exception e) {
			logger.error("交易地址查询失败", e);
		}
	}


	private String enableStaticQRIS(String json, String countryCode, boolean isSupportedStaticQr){

		// 1. 解析 JSON 字符串为 JSONObject
		JSONObject root = JSONObject.parseObject(json);
		// 2. 逐层获取嵌套对象
		JSONObject idObj = root.getJSONObject(countryCode);         // 获取 ID 对象
		JSONObject tcObj = idObj.getJSONObject("tc");        // 获取 tc 对象
		// 3. 修改 qs 的值
		if(isSupportedStaticQr){
			tcObj.put("qs", "c");
		}else{
			tcObj.put("qs", "");
		}


		// 4. 转回 JSON 字符串
		return root.toJSONString();
	}

}
