package com.linkpay.channel.channel.kaidianbao.impl;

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
import com.linkpay.channel.response.SaleResponseEntity;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.crypto.Des;
import com.linkpay.framework.util.RandomUtil;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.gateway.key.KeyState;
import com.linkpay.gateway.key.KeyStateCodec;
import com.linkpay.gateway.message.Message;
import com.linkpay.term.bean.TermInfoBean;

import com.alibaba.fastjson2.JSONObject;
/**
 * 刷卡消费
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-9 下午5:05:43
 */
public class KaiDianBaoSale extends AbstractKaiDianBao {

	@Override
	protected void buildByContext(Context context, KeyState sign, Message request, BankMerchBean merch, TermInfoBean term) throws Exception {
		KaiDianBaoHandler kaiDianBaoHandler = (KaiDianBaoHandler) handler;
		TxnContext txn = TxnContext.of(context);
		BankTransBean trans = txn.trans();
		ISOMsg pos = txn.request();
		request.setMti("0200");
		if (pos.hasField(2)) {
			request.setField(2, pos.getString(2));
		}
		request.setField(3, "000000");
		request.setField(4, pos.getString(4));
		request.setField(11, sign.getTraceno());
		if (pos.hasField(14)) {
			request.setField(14, pos.getString(14));
		}
		if (pos.hasField(22)) {
			request.setField(22, pos.getString(22));
		}
		if (pos.hasField(23)) {
			request.setField(23, pos.getString(23));
		}
		request.setField(25, "00");
		request.setField(26, "06");

		if(pos.hasField(35) || pos.hasField(36)){
			KeyState remarkKeyState = KeyStateCodec.decode(JSONObject.parseObject(merch.getRemark()));
			byte[] tek = ISOUtil.hex2byte(remarkKeyState.getTrack());
			byte[] randomTek = ISOUtil.hex2byte(RandomUtil.getDesKey(32));

			//1.随机生成一个实时的磁道加密密钥
			//2.使用下载主密钥的时候下发的磁道密钥明文对其加密，置于30域
			//3.使用实时的磁道加密密钥对磁道信息进行加密
			request.setField(30, ISOUtil.byte2hex(Des.encrypt(tek, randomTek)));//终端密钥(16字节的TDK密文，当磁道信息存在时出现)
			traceEncrypt(pos, request, term, randomTek, 35);
			traceEncrypt(pos, request, term, randomTek, 36);
		}

		request.setField(41, merch.getChannelTermno());
		request.setField(42, merch.getChannelMerchno());

		Map<String, String> posField51 = txn.posField51();
		Map<String, String> channelField46 = new HashMap<String, String>();
		channelField46.put("04", "02");
		channelField46.put("05", posField51.get("DF01"));
		channelField46.put("06", trans.getCardno().substring(trans.getCardno().length() - 6));//加密随机因子(取卡号最后6位)
		Map<String, String> posField46 = txn.posField46();
		if(posField46.containsKey("04")){
			channelField46.put("07", posField46.get("04"));// 硬件序列号密文数据
		}
		channelField46.put("08", "V0.0.5.0");//应用程序版本号
		request.setField(46, kaiDianBaoHandler.buildField46(channelField46, true));//

		request.setField(49, "156");
		pinBlock(pos, request, term, sign.getTpk());
		request.setField(53, "2610000000000000");
		if(pos.hasField(55)){
			request.setField(55, pos.getString(55));
		}
		request.setField(60, "22" + sign.getBatchno() + "000601");

		/**  设置开店宝的定位信息  **/
		if(!StrUtil.isEmpty(trans.getAddress())){
			int index = trans.getAddress().indexOf(",");
			Map<String, String> channelField62 = new HashMap<String, String>();
			if(index == -1){
				channelField62.put("FF02", trans.getAddress());
			}else{
				channelField62.put("FF02", trans.getAddress().substring(0, index));
			}
			request.setField(62, kaiDianBaoHandler.buildField62(channelField62));
		}
		request.setField(63, "CUP".getBytes());
		setMacValue(request, sign);
	}

	@Override
	public ResponseEntity parseResponse(ISOMsg response) throws Exception {
		SaleResponseEntity entity = new SaleResponseEntity();
		buildResponseEntity(entity, response);
		if ("00".equals(entity.getRespCode())) {
			/**  设置清算日期  **/
			entity.setSettleDate(response.getString(15));
			/**  设置授权号  **/
			entity.setAuthNo(response.getString(38));
			/**  设置参考号  **/
			String field37 = response.getString(37);
			entity.setRefNo(new String(ISOUtil.hex2byte(field37)));
			/**  设置订单号  **/
			entity.setOrderNo(null);
			/**  设置电子签购单地址  **/
			entity.setUrl(null);
		}
		return entity;
	}
}
