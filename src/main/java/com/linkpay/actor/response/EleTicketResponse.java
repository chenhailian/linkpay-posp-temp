package com.linkpay.actor.response;

import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.response.EleTicketEntity;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.system.service.ParamService;
import com.linkpay.util.ContextUtil;

/**
 * 电子小票<br/>
 * 通过该接口可以获取到电子小票的网址<br/>
 * 由于大部分渠道不支持该接口，因此该接口上送给渠道的时候，可以固定返回某一个网址。<br/>
 * 返回的网址放在46域当中
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:51:27
 */
public class EleTicketResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);

	/**
	 * 返回电子小票的链接
	 */
	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		EleTicketEntity eleTicketEntity = (EleTicketEntity) entity;
		if (StrUtil.isEmpty(eleTicketEntity.getUrl())){
			Map<String, String> posField51 = ContextUtil.getPosField51(context);
			String url = paramService.getStringByCode("BANK_MERCH_URL");
			logger.info("查询到提示电子小票的二维码链接 ==> " + url);
			url = url.replace("[DF01]", encrypt(posField51.get("DF01")));
			url = url.replace("[DF02]", encrypt(posField51.get("DF02")));
			response.set(46, url.getBytes());
		}else{
			response.set(46, eleTicketEntity.getUrl().getBytes());
		}
	}

}
