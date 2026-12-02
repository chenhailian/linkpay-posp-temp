package com.linkpay.type;

import org.jpos.iso.ISOMsg;

import com.linkpay.framework.util.I18nUtil;
import com.linkpay.framework.util.StrUtil;

/**
 * POS的交易类型
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:15:59
 */
public class TypeFactory {

	/**
	 * 查询POS的交易类型
	 *
	 * @param msg
	 * @return
	 */
	public static Type query(ISOMsg msg) {
		String field0 = msg.getString(0);
		String field3 = msg.getString(3);
		String field25 = msg.getString(25);

		/** 初始化60域信息 **/
		String field60 = msg.getString(60);
		String field60_1 = "";
		String field60_3 = "";
		if (!StrUtil.isEmpty(field60)) {
			if (field60.length() >= 11) {
				field60_1 = field60.substring(0, 2);
				field60_3 = field60.substring(8, 11);
			} else {
				if (field60.length() >= 8) {
					field60_1 = field60.substring(0, 2);
				}
			}
		}
		if ("0200".equals(field0) || "0210".equals(field0)) {
			if ("000000".equals(field3)) {// 刷卡消费
				if ("00".equals(field25) && "22".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 41, 42, 46, 49, 60, 64 };
					return new Type("0200000000", I18nUtil.getMessage("txn.type.sale"), field);

				} else {
					// 聚合支付消费的25域和60.1域有误
				}
			} else if ("690000".equals(field3)) {// 聚合支付消费
				if ("00".equals(field25) && "26".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 41, 42, 49, 51, 60, 62, 64 };
					return new Type("0200690000", I18nUtil.getMessage("txn.type.qrcode.sale"), field);

				} else {
					// 聚合支付消费的25域和60.1域有误
				}
			} else if ("700000".equals(field3)) {// 聚合支付查询
				if ("01".equals(field60_1)) {
					int[] field = { 0, 3, 11, 41, 42, 51, 60, 61, 64 };
					return new Type("0200700000", I18nUtil.getMessage("txn.type.qrcode.query"), field);
				}
			} else if ("200000".equals(field3)) {// 消费撤销
				if ("00".equals(field25) && "23".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 };
					return new Type("0200200000", I18nUtil.getMessage("txn.type.void"), field);
				}
			}
		} else if ("0220".equals(field0) || "0230".equals(field0)) {
			 if ("200000".equals(field3)) {// 退货
				if ("00".equals(field25) && "25".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 37, 41, 42, 49, 60, 61, 62, 64 };
					return new Type("0220200000", I18nUtil.getMessage("txn.type.refund"), field);
				}
			}
		} else if ("0400".equals(field0) || "0410".equals(field0)) {// 冲正交易
			if ("000000".equals(field3)) {// 消费冲正
				if ("00".equals(field25) && "22".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 39, 41, 42, 49, 60, 64 };
					return new Type("0400000000", I18nUtil.getMessage("txn.type.sale.reversal"), field);
				}
			} else if (field3 != null && field3.startsWith("20")) {// 撤销冲正
				if ("00".equals(field25) && "23".equals(field60_1)) {
					int[] field = { 0, 3, 4, 11, 22, 25, 37, 39, 41, 42, 49, 60, 61, 64 };
					return new Type("0400200000", I18nUtil.getMessage("txn.type.void.reversal"), field);
				}
			}
		} else if ("0800".equals(field0) || "0810".equals(field0)) {// 管理类的交易
			if ("004".equals(field60_3)) {
				int[] field = { 0, 11, 41, 42, 46, 51, 60, 63 };
				return new Type("0800004", I18nUtil.getMessage("txn.type.sign.in"), field);

			} else if ("390".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.blacklist.download"), new int[] {});

			} else if ("360".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.mag.param.download"), new int[] {});

			} else if ("361".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.mag.param.download.end"), new int[] {});

			} else if ("370".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.key.download"), new int[] {});

			} else if ("371".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.key.download.end"), new int[] {});

			} else if ("380".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.param.download"), new int[] {});

			} else if ("381".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.param.download.end"), new int[] {});

			} else if ("410".equals(field60_3)) {
				int[] field = { 0, 41, 42, 51, 60, 62 };
				return new Type("0800410", I18nUtil.getMessage("txn.type.master.key.download"), field);

			} else if ("510".equals(field60_3)) {
				int[] field = { 0, 51, 60 };
				return new Type("0800510", I18nUtil.getMessage("txn.type.address.query"), field);

			}
		} else if ("0820".equals(field0) || "0830".equals(field0)) {// 管理类的交易
			if ("301".equals(field60_3)) {
				int[] field = { 0, 11, 41, 42, 60 };
				return new Type("0820301", I18nUtil.getMessage("txn.type.line.check"), field);

			} else if ("002".equals(field60_3)) {
				int[] field = { 0, 11, 41, 42, 60 };
				return new Type("0820002", I18nUtil.getMessage("txn.type.sign.out"), field);

			} else if ("362".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.status.upload"), new int[] {});

			} else if ("372".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.key.query"), new int[] {});

			} else if ("382".equals(field60_3)) {
				return new Type("0000000", I18nUtil.getMessage("txn.type.ic.param.query"), new int[] {});

			}
		} else if ("0900".equals(field0) || "0910".equals(field0)) {//电子小票
			int[] field = { 0, 37, 41, 51, 61};
			return new Type("0900", I18nUtil.getMessage("txn.type.receipt"), field);

		} else if ("0920".equals(field0) || "0930".equals(field0)) {//电子签名上送
			if ("07".equals(field60_1)) {
				int[] field = { 0, 2, 4, 11, 15, 37, 41, 42, 51, 55, 60, 62, 64 };
				return new Type("0920", I18nUtil.getMessage("txn.type.signature.upload"), field);

			}
		} else if ("0940".equals(field0) || "0950".equals(field0)) {//获取支付二维码
			int[] field = { 0, 37, 63 };
			return new Type("0940", I18nUtil.getMessage("txn.type.qrcode.get"), field);
		} else if ("1900".equals(field0) || "1910".equals(field0)) {//其它
			int[] field = { 0, 41, 42, 51, 64 };
			return new Type("1900", I18nUtil.getMessage("txn.type.merchant.manage"), field);

		}
		return new Type("0000000", I18nUtil.getMessage("txn.type.unknown"), new int[] {});
	}
}
