package com.linkpay.type;

import org.jpos.iso.ISOMsg;

import com.linkpay.framework.util.I18nUtil;

/**
 * POS的交易类型工厂
 *
 * <p>
 * 识别逻辑已下沉到 {@link TxnTypeMatcher}（单一事实来源），本工厂只负责：
 * 调用识别器得到 {@link TxnTypeMatch} 结果，并组装出值对象 {@link Type}
 * （含 code、经 i18n 解析的 name、以及必填域），同时把 {@link TxnType} 注入其中。
 * </p>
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
		TxnTypeMatch match = TxnTypeMatcher.match(msg);
		TxnType txnType = match.getType();

		Type type = new Type();
		type.setTxnType(txnType);
		type.setName(I18nUtil.getMessage(match.getEffectiveI18nKey()));
		type.setField(txnType.getRequiredFields());
		return type;
	}

}
