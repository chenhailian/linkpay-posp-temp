package com.linkpay.channel.channel;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoSale;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoEleSign;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoQrcodePay;
import com.linkpay.channel.channel.kaidianbao.impl.KaiDianBaoQrcodeQuery;
import com.linkpay.channel.inter.ChannelRedirect;
import com.linkpay.type.Type;

/**
 * 渠道路由的工厂类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-4 下午12:24:42
 */
public class ChannelFactory {

	/**
	 * 查询所走的渠道
	 *
	 * @param channel
	 * @param type
	 * @return
	 * @throws Exception
	 */
	public static ChannelRedirect query(BankChannelBean channel, Type type) throws Exception {
		String appCode = channel.getAppCode();
		if ("KDB".equals(appCode)) {
			return queryByKaiDianBao(type);
		}
//		else if ("LY".equals(appCode)) {
//			return queryByLiaoYuan(bizCode);
//		}
//		else if ("CJ".equals(appCode)) {
//			return queryByChangJie(bizCode);
//		} else if ("SXYL".equals(appCode)) {
//			return queryBySxyl(bizCode);
//		}
        return null;
    }

	/**
	 * 查询开店宝的接口
	 *
	 * @param type
	 * @return
	 * @throws Exception
	 */
	private static ChannelRedirect queryByKaiDianBao(Type type) throws Exception {
		if (type.isSale()) {// 消费
			return new KaiDianBaoSale();
		} else if (type.isQrcode()) {// 聚合支付消费
			return new KaiDianBaoQrcodePay();
		} else if (type.isQuery()) {// 聚合支付查询
			return new KaiDianBaoQrcodeQuery();
		} else if (type.isEleSignOrTicket()) {// 电子签名上送
			return new KaiDianBaoEleSign();
		} else {
			return null;
		}
	}


	/**
	 * 查询燎原的接口
	 *
	 * @param bizCode
	 * @return
	 * @throws Exception
	 */
//	private static ChannelRedirect queryByLiaoYuan(String bizCode) throws Exception {
//		if ("0200000000".equals(bizCode)) {// 消费
//			return new LiaoYuanConsum();
//		} else if ("0200690000".equals(bizCode)) {// 聚合支付消费
//			return new LiaoYuanQrcodePay();
//		} else if ("0200700000".equals(bizCode)) {// 聚合支付查询
//			return new LiaoYuanQrcodeQuery();
//		} else if ("0900".equals(bizCode)) {// 电子小票
//			return new LiaoYuanEleTicket();
//		} else if ("0920".equals(bizCode)) {// 电子签名上送
//			return new LiaoYuanEleSign();
//		} else {
//			return null;
//		}
//	}

	/**
	 * 查询畅捷的接口
	 *
	 * @param bizCode
	 * @return
	 * @throws Exception
	 */
//	private static ChannelRedirect queryByChangJie(String bizCode) throws Exception {
//		if ("0200000000".equals(bizCode)) {// 消费
//			return new ChangJieConsum();
//		} else if ("0200690000".equals(bizCode)) {// 聚合支付消费
//			return new ChangJieQrcodePay();
//		} else if ("0200700000".equals(bizCode)) {// 聚合支付查询
//			return new ChangJieQrcodeQuery();
//		} else {
//			return null;
//		}
//	}

	/**
	 * 查询山西易联的接口
	 *
	 * @param bizCode
	 * @return
	 * @throws Exception
	 */
//	private static ChannelRedirect queryBySxyl(String bizCode) throws Exception {
//		if ("0200000000".equals(bizCode)) {// 消费
//			return new YiLianConsum();
//		} else {
//			return null;
//		}
//	}

}
