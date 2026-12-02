package com.linkpay.channel.liaoyuan;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.pos.PosHandler;

/**
 * 燎原报文的处理器<br/>
 * 由于POS报文是按照燎原的接口来做的，因此本处理器直接继承POS报文的处理器即可。
 * 
 * @project pay-pos-qf
 * @author 李安国
 * @date 2024-10-20 上午10:39:19
 */
public class LiaoYuanHandler extends PosHandler {

	/**
	 * 获取燎原渠道的应用代码
	 */
	@Override
	public String getAppCode() {
		return "LY";
	}

	/**
	 * 获取燎原渠道的名称
	 */
	@Override
	public String getName() {
		return "燎原";
	}

	/**
	 * 获取燎原渠道的报文唯一标识。<br/>
	 * 由于燎原渠道里面支持的钱宝通道，交易的时候会改变下发的报文头信息，故此只能使用报文体里面的关键信息来匹配原始报文；<br/>
	 * 另外燎原渠道部分返回失败的报文，只有交易类型和响应码说明，缺少关键的报文信息，此时只能使用报文头进行匹配原始报文；<br/>
	 * 因此，燎原通道获取报文的唯一标识需要支持这2种情况。<br/>
	 * 如果使用报文头作为标识，则取报文头的第2域。由于参考号为12位，且报文头的第2域也只有12位；<br/>
	 * 但是为了区分主密钥下载、签到和交易，因此需要将主密钥下载使用0开头，签到使用1开头，交易使用2开头进行区分。<br/>
	 * <br/>
	 * <br/>
	 * 如果使用报文体作为标识，则需要分别取以下报文体的关键子域:<br/>
	 * <br/>
	 * 如果是主密钥下载和签到交易，取：<br/>
	 * 第0域(交易类型)+第51.DF02域(机身号)+第60.3域(交易子类型)<br/>
	 * <br/>
	 * 如果是其他类型的交易，则取:<br/>
	 * 第0域(交易类型)+第3域(交易处理码)+第11域(流水号)+第41域(终端号)+第42域(商户号)<br/>
	 * 
	 */
	@Override
	public String getPacketKey(ISOMsg msg) {
		String merchno = msg.getString(42);
		String header = ISOUtil.byte2hex(msg.getHeader());
		String field0 = msg.getString(0);
		/**************************************************************
		 * 第0域的消息类型自动转成发送给渠道的时候使用的交易类型 <br/>
		 * 例如：<br/>
		 * 0210自动转成0200<br/>
		 **************************************************************/
		int index = Integer.parseInt(field0.substring(2, 3));
		if (index % 2 == 1) {
			field0 = field0.substring(0, 2) + (index - 1) + field0.substring(3);
		}
		if ("0800".equals(field0)) {// 主密钥下载的时候，使用报文头作为关键字
			String field60 = msg.getString(60);
			if (field60.length() >= 11 && "410".equals(field60.substring(8, 11))) {
				return header.substring(10);
			}
		}
		if (merchno == null || merchno.startsWith("848")) {
			// 当前为钱宝通道，只能使用报文体的关键信息匹配发送的原始报文
			StringBuffer sb = new StringBuffer();
			sb.append(field0);
			if (msg.hasField(3)) {
				sb.append(msg.getString(3));
			}
			/** 扫码查询的时候，流水号不能相同 **/
			if (msg.hasField(11)) {
				sb.append(msg.getString(11));
			}
			if (msg.hasField(41)) {
				sb.append(msg.getString(41));
			}
			if (msg.hasField(42)) {
				sb.append(msg.getString(42));
			}
			return sb.toString();
		} else {
			return header.substring(10);
		}
	}

}
