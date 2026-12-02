package com.linkpay.type;

import org.jpos.iso.ISOMsg;

import com.linkpay.framework.util.StrUtil;

/**
 * 交易类型识别器（单一事实来源）。
 *
 * <p>
 * 从一条 ISO8583 报文识别出对应的 {@link TxnType}，识别条件为：
 * MTI（第 0 域）、交易处理代码（第 3 域）、服务点条件代码（第 25 域）、
 * 以及第 60 域的第一/第三部分（field60_1 / field60_3）。
 * </p>
 *
 * <p>
 * 本识别逻辑完整承接原 {@code com.linkpay.type.TypeFactory.query(ISOMsg)} 与
 * {@code com.linkpay.channel.pos.PosFilter.typeMemo(ISOMsg)} 中重复的两份 if/else，
 * 收敛为唯一实现，供二者复用，避免后续漂移。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public final class TxnTypeMatcher {

	private TxnTypeMatcher() {
	}

	/**
	 * 按业务处理代码解析对应的交易类型枚举。
	 *
	 * <p>用于兼容 {@link Type} 仅持有 code 的旧构造路径（未被注入 TxnType 时惰性解析）。</p>
	 *
	 * @param code 业务处理代码，可为 null
	 * @return 对应枚举，未匹配返回 {@link TxnType#UNKNOWN}
	 */
	public static TxnType resolveByCode(String code) {
		if (code == null) {
			return TxnType.UNKNOWN;
		}
		for (TxnType t : TxnType.values()) {
			if (t.getCode().equals(code)) {
				return t;
			}
		}
		return TxnType.UNKNOWN;
	}

	/**
	 * 识别交易类型。
	 *
	 * @param msg ISO8583 报文
	 * @return 识别结果（含类型与可选说明覆盖）
	 */
	public static TxnTypeMatch match(ISOMsg msg) {
		String field0 = msg.getString(0);
		String field3 = msg.getString(3);
		String field25 = msg.getString(25);

		// 初始化 60 域信息
		String field60 = msg.getString(60);
		String field60_1 = "";
		String field60_3 = "";
		if (!StrUtil.isEmpty(field60)) {
			if (field60.length() >= 11) {
				field60_1 = field60.substring(0, 2);
				field60_3 = field60.substring(8, 11);
			} else if (field60.length() >= 8) {
				field60_1 = field60.substring(0, 2);
			}
		}

		if ("0200".equals(field0) || "0210".equals(field0)) {
			if ("000000".equals(field3)) { // 刷卡消费
				if ("00".equals(field25) && "22".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.SALE);
				}
			} else if ("690000".equals(field3)) { // 聚合支付消费
				if ("00".equals(field25) && "26".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.QRCODE_PAY);
				}
			} else if ("700000".equals(field3)) { // 聚合支付查询
				if ("01".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.QRCODE_QUERY);
				}
			} else if ("200000".equals(field3)) { // 消费撤销
				if ("00".equals(field25) && "23".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.VOID);
				}
			}
		} else if ("0220".equals(field0) || "0230".equals(field0)) {
			if ("200000".equals(field3)) { // 退货
				if ("00".equals(field25) && "25".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.REFUND);
				}
			}
		} else if ("0400".equals(field0) || "0410".equals(field0)) { // 冲正交易
			if ("000000".equals(field3)) { // 消费冲正
				if ("00".equals(field25) && "22".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.SALE_REVERSAL);
				}
			} else if (field3 != null && field3.startsWith("20")) { // 撤销冲正
				if ("00".equals(field25) && "23".equals(field60_1)) {
					return new TxnTypeMatch(TxnType.VOID_REVERSAL);
				}
			}
		} else if ("0800".equals(field0) || "0810".equals(field0)) { // 管理类交易
			if ("004".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.SIGN_IN);
			} else if ("410".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.KEY_DOWN);
			} else if ("510".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.ADDRESS);
			} else if ("390".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.blacklist.download");
			} else if ("360".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.mag.param.download");
			} else if ("361".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.mag.param.download.end");
			} else if ("370".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.key.download");
			} else if ("371".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.key.download.end");
			} else if ("380".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.param.download");
			} else if ("381".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.param.download.end");
			}
		} else if ("0820".equals(field0) || "0830".equals(field0)) { // 管理类交易
			if ("301".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.LINE_CHECK);
			} else if ("002".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.SIGN_OUT);
			} else if ("362".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.status.upload");
			} else if ("372".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.key.query");
			} else if ("382".equals(field60_3)) {
				return new TxnTypeMatch(TxnType.UNKNOWN, "txn.type.ic.param.query");
			}
		} else if ("0900".equals(field0) || "0910".equals(field0)) { // 电子小票
			return new TxnTypeMatch(TxnType.ELE_TICKET);
		} else if ("0920".equals(field0) || "0930".equals(field0)) { // 电子签名上送
			if ("07".equals(field60_1)) {
				return new TxnTypeMatch(TxnType.ELE_SIGN);
			}
		} else if ("0940".equals(field0) || "0950".equals(field0)) { // 获取支付二维码
			return new TxnTypeMatch(TxnType.QRCODE_GET);
		} else if ("1900".equals(field0) || "1910".equals(field0)) { // 其它
			return new TxnTypeMatch(TxnType.MERCH_MNG);
		}

		return new TxnTypeMatch(TxnType.UNKNOWN);
	}

}
