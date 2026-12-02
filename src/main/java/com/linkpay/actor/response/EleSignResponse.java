package com.linkpay.actor.response;

import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.EleSignEntity;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.util.ContextUtil;

/**
 * 电子签名<br/>
 * 通过该接口可以获取到电子签名的网址<br/>
 * 由于大部分渠道不支持该接口，因此该接口上送给渠道的时候，可以固定返回某一个网址。<br/>
 * 返回的网址放在51域的DF04标签中
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:51:27
 */
public class EleSignResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);

	@Override
	protected boolean enableMac() throws Exception {
		return true;
	}

	/**
	 * 设置电子签购单的地址
	 */
	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		Map<String, String> param = ContextUtil.getPosField51(context);
		EleSignEntity eleSignEntity = (EleSignEntity) entity;
		if (StrUtil.isEmpty(eleSignEntity.getUrl())) {
			Map<String, String> posField51 = ContextUtil.getPosField51(context);
			String url = paramService.getStringByCode("BANK_MERCH_URL");
			logger.info("查询到提示电子签名的二维码链接 ==> " + url);
			url = url.replace("[DF01]", encrypt(posField51.get("DF01")));
			url = url.replace("[DF02]", encrypt(posField51.get("DF02")));
			param.put("DF04", url);// 电子签购单url
		} else {
			param.put("DF04", eleSignEntity.getUrl());// 电子签购单url
		}
		response.set(51, posHandler.buildField51(param));
	}

}
