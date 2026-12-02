package com.linkpay.actor.response;

import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.system.service.ParamService;
import com.linkpay.util.ContextUtil;
/**
 * 其它的，通用的响应信息
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午4:54:52
 */
public class MerchMngResponse extends ResponseActor {

	/**
	 * 系统参数的业务处理层
	 */
	private ParamService paramService = new ParamService(logger);

	@Override
	protected void processMessage(Context context, ISOMsg response, ResponseEntity entity) throws Exception {
		String respCode = response.getString(39);
		if (!"00".equals(respCode)) {
			return;
		}
		Map<String, String> param = ContextUtil.getPosField51(context);

		/** 初始化二维码的跳转链接 **/
		String url = paramService.getStringByCode("BANK_MERCH_URL");
		logger.info("查询到提示注册的二维码链接 ==> " + url);
		url = url.replace("[DF01]", encrypt(param.get("DF01")));
		url = url.replace("[DF02]", encrypt(param.get("DF02")));

		response.set(46, url.getBytes());//二维码连接
	}

}
