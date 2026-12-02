package com.linkpay.channel.liaoyuan.impl;

import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.channel.liaoyuan.LiaoYuanHandler;
import com.linkpay.channel.liaoyuan.abs.AbstractLiaoYuan;
import com.linkpay.channel.response.QrcodeEntity;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.gateway.key.KeyState;

import com.linkpay.gateway.message.Message;

import com.linkpay.context.TxnContext;


/**
 * 聚合支付消费
 * @project pay-pos-qf
 * @author 李安国
 * @date 2024-9-9 下午4:51:10
 */
public class LiaoYuanQrcodePay extends AbstractLiaoYuan {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		BankTransBean trans = (BankTransBean)context.get("trans");
		ISOMsg pos = TxnContext.of(context).request();
		request.setMti("0200");// 消息类型
		request.setField(3, "690000");
		request.setField(4, pos.getString(4));
		request.setField(11, sign.getTraceno());
		request.setField(22, pos.getString(22));// 032: 主扫（C 扫 B）,031:被扫（B 扫C）
		request.setField(25, "00");
		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());
		if (pos.hasField(46)) {
			request.setField(46, pos.getString(46));
		}
		request.setField(49, "156");
		if (pos.hasField(51)) {
			request.setField(51, pos.getString(51));
		}
		request.setField(60, "26" + sign.getBatchno());// 26+批次号
		if(!StrUtil.isEmpty(trans.getAddress())){
			int index = trans.getAddress().indexOf(",");
			if(index == -1){
				request.setField(62, trans.getAddress().getBytes());
			}else{
				request.setField(62, trans.getAddress().substring(0, index).getBytes());
			}
		}
		setMacValue(request, sign);
	}


	@Override
	public ResponseEntity parseResponse(Message response) throws Exception {
		LiaoYuanHandler liaoYuanHandler = (LiaoYuanHandler) handler;
		QrcodeEntity entity = new QrcodeEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode()) || "D8".equals(entity.getRespCode())) {
			/**  重置响应码和说明  **/
			entity.setStatus(1);//处理中
			entity.setMessage("处理中");
			
			/**  设置清算日期  **/
			entity.setSettleDate(response.getField(15));
			/**  设置授权号  **/
			entity.setAuthno(response.getField(38));
			/**  设置参考号  **/
			String field37 = response.getField(37);
			entity.setRefno(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			String field51 = response.getField(51);
			Map<String, String> channelField51 = liaoYuanHandler.mapFromF51(field51);
			entity.setOrderno(channelField51.get("DF03"));
			/**  设置电子签购单地址  **/
			entity.setUrl(channelField51.get("DF04"));
			/**  设置支付链接  **/
			entity.setPayUrl(channelField51.get("DF05"));
		}else{
			entity.setStatus(3);//失败
		}
		return entity;
	}
}
