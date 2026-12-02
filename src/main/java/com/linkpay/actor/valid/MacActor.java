package com.linkpay.actor.valid;

import java.io.Serializable;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.util.ContextUtil;
import com.linkpay.util.MacUtil;

import com.alibaba.fastjson.JSONObject;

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
		ISOMsg request = ContextUtil.getPosRequestMsg(context);
		TermInfoBean term = ContextUtil.getPlatformTerm(context);
		try {
			if(StrUtil.isEmpty(term.getRemark())){
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("mac.key.not.downloaded"));
				return ABORTED | NO_JOIN;
			}
			JSONObject remark = JSONObject.parseObject(term.getRemark());
			if(!remark.containsKey("down")){
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("mac.key.not.downloaded"));
				return ABORTED | NO_JOIN;
			}
			if(!remark.containsKey("sign")){
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("mac.not.signed.in"));
				return ABORTED | NO_JOIN;
			}

			logger.info("Verify the MAC From EDC");
			JSONObject sign = remark.getJSONObject("sign");
			String tak = sign.getString("tak");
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
				ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("mac.validation.failed"));
				return ABORTED | NO_JOIN;
			}
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("mac.validation.failed"));
			logger.error("Verify MAC Failed", e);
			return ABORTED | NO_JOIN;
		}
	}

}
