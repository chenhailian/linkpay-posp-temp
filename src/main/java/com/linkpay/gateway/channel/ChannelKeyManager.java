package com.linkpay.gateway.channel;

import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.gateway.key.KeyState;

/**
 * 渠道密钥管理 SPI。
 *
 * <p>
 * 将原本耦合在 {@code AbstractComm} 中的「密钥」职责剥离为独立可插拔组件，
 * 负责主密钥下载（downKey）与签到（signIn）及密钥有效性判断，
 * 不涉及通讯细节与字段映射。
 * </p>
 *
 * <p>
 * 不同渠道的密钥体系（8583 的 TMK/TPK/TAK 校验，或 HTTP 的 token/签名）各自实现本接口。
 * 密钥态以强类型 {@link KeyState} 传递，避免 JSONObject 字符串散点访问；
 * 与 remark 字符串的转换由 {@code KeyStateCodec} 在持久化边界完成。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public interface ChannelKeyManager {

	/**
	 * 判断工作密钥是否有效（是否已签到）。
	 *
	 * @param keyState 密钥态
	 * @return 有效返回 true
	 */
	boolean chkIfSignIn(KeyState keyState);

	/**
	 * 判断主密钥是否已下载。
	 *
	 * @param keyState 密钥态
	 * @return 已下载返回 true
	 */
	boolean chkIfDownKey(KeyState keyState);

	/**
	 * 下载渠道主密钥。
	 *
	 * @param context 交易上下文
	 * @param merch 渠道商户信息
	 * @param refno 交易参考号
	 * @return 主密钥下载态
	 * @throws Exception 下载失败
	 */
	KeyState downKey(Context context, BankMerchBean merch, String refno) throws Exception;

	/**
	 * 进行签到、获取工作密钥。
	 *
	 * @param context 交易上下文
	 * @param merch 渠道商户信息
	 * @param refno 交易参考号
	 * @return 签到态（含工作密钥）
	 * @throws Exception 签到失败
	 */
	KeyState signIn(Context context, BankMerchBean merch, String refno) throws Exception;
}
