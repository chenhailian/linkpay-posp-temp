package com.linkpay.channel.channel.kaidianbao.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.channel.kaidianbao.KaiDianBaoHandler;
import com.linkpay.channel.channel.kaidianbao.abs.AbstractKaiDianBao;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;

import com.alibaba.fastjson2.JSONObject;
/**
 * 聚合支付交易查询
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午4:49:50
 */
public class KaiDianBaoQrcodeQuery extends AbstractKaiDianBao {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		BankTransBean trans = TxnContext.of(context).orialTrans();

		request.setMti("0300");
		request.setField(3, "801002");
		request.setField(11, trans.getChannelTraceno());
		Date date = new Date();
		request.setField(12, TIME_FORMAT.format(date));//交易时间
		request.setField(13, DATE_FORMAT.format(date));//交易日期
		if(trans.getInputType() == 31){
			request.setField(25, "69");// 67\68 扫码支付,69 条码支付
		}else if(trans.getInputType() == 32){
			request.setField(25, "68");// 67\68 扫码支付,69 条码支付
		}
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());

		Map<String, String> channelField48 = new HashMap<String, String>();
		channelField48.put("C1", "C802000");// C800000-聚合支付,C801000-支付宝支付,C802000-微信支付,C803000-银联二维码支付
		channelField48.put("C2", trans.getOrderno());// 客户端请求流水号
		request.setField(48, kaiDianBaoHandler.buildField48(channelField48));
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(ISOMsg response) throws Exception {
		QrcodeEntity entity = new QrcodeEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode()) || "D8".equals(entity.getRespCode())) {
			/**  重置响应码和说明  **/
			if("00".equals(entity.getRespCode())){
				entity.setStatus(2);//成功
				entity.setMessage("成功");
			}else if("D8".equals(entity.getRespCode())){
				entity.setStatus(1);//处理中
				entity.setMessage("处理中");
			}

			/**  设置清算日期  **/
			entity.setSettleDate(response.getString(15));
			/**  设置授权号  **/
			entity.setAuthno(response.getString(38));
			/**  设置参考号  **/
			String field37 = response.getString(37);
			entity.setRefno(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			entity.setOrderno(null);
			/**  设置电子签购单地址  **/
			entity.setUrl(null);
		}else{
			entity.setStatus(3);//失败
		}
		return entity;
	}
}
