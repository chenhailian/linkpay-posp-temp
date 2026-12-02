package com.linkpay.actor.valid;

import java.io.Serializable;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.key.KeyStateCodec;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.MacUtil;

import com.alibaba.fastjson2.JSONObject;

/**
 * MAC验证
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class MacActor extends AbstractActor {

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		TxnContext txn = TxnContext.of(context);
		ISOMsg request = txn.request();
		TermInfoBean term = txn.platformTerm();
		try {
			if(StrUtil.isEmpty(term.getRemark())){
				txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("mac.key.not.downloaded"));
				return ABORTED | NO_JOIN;
			}
			KeyState keyState = KeyStateCodec.decode(JSONObject.parseObject(term.getRemark()));
			if(!keyState.hasDownloaded()){
				txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("mac.key.not.downloaded"));
				return ABORTED | NO_JOIN;
			}
			if(!keyState.hasSignedIn()){
				txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("mac.not.signed.in"));
				return ABORTED | NO_JOIN;
			}

			logger.info("Verify the MAC From EDC");
			String tak = keyState.getTak();
//			logger.info("TAK:" + tak);
			String hex = ISOUtil.byte2hex(request.pack());
			hex = hex.substring(0, hex.length() - 16);
//			logger.info("源数据:" + hex.toUpperCase());
			byte[] key = ISOUtil.hex2byte(tak);
			byte[] src = ISOUtil.hex2byte(hex);
			String result = ISOUtil.byte2hex(MacUtil.ecb(key, src));
			logger.info("MAC Result:" + result);

			if(result.equalsIgnoreCase(request.getString(64))){
				logger.info("Verify MAC Successful");
				return PREPARED | NO_JOIN;
			}else{
				logger.info("Verify MAC Failed");
				txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("mac.validation.failed"));
				return ABORTED | NO_JOIN;
			}
		} catch (Exception e) {
			txn.respInfo(cfg.get("error-code"), I18nUtil.getMessage("mac.validation.failed"));
			logger.error("Verify MAC Failed", e);
			return ABORTED | NO_JOIN;
		}
	}

}
