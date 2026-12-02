package com.linkpay.context;

import java.util.Date;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOSource;
import org.jpos.transaction.Context;

import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.type.TypeFactory;

/**
 * 强类型交易上下文。
 *
 * <p>
 * 包装 jpos 的 {@link Context}，为交易链路提供类型安全的读写访问，
 * 取代旧工具类中「字符串 key + Object 强转」的松散用法，
 * 消除编译期的类型不匹配与 key 拼写错误隐患。
 * </p>
 *
 * <p>
 * 用法：通过 {@link #of(Context)} 从 jpos Context 包装一次，
 * 之后全程以强类型 getter/setter 访问交易数据，例如 {@code ctx.type()}、{@code ctx.order()}。
 * </p>
 *
 * <p>
 * 本类是旧工具类的强类型替代，底层仍与 jpos Context 共享同一份数据，
 * 因此参与者之间（AppListener / Actor / Channel）的数据传递语义保持不变。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class TxnContext {

	private final Context ctx;

	private TxnContext(Context ctx) {
		if (ctx == null) {
			throw new IllegalArgumentException("Context 不能为空");
		}
		this.ctx = ctx;
	}

	/**
	 * 从 jpos Context 包装为强类型交易上下文。
	 *
	 * @param ctx jpos Context
	 * @return 强类型交易上下文
	 */
	public static TxnContext of(Context ctx) {
		return new TxnContext(ctx);
	}

	/**
	 * 获取底层 jpos Context（供兼容旧代码过渡使用）。
	 *
	 * @return 底层 Context
	 */
	public Context unwrap() {
		return ctx;
	}

	// ============ 通用访问 ============

	private Object get(String key) {
		return ctx.get(key);
	}

	private void put(String key, Object value) {
		ctx.put(key, value);
	}

	private String getString(String key) {
		return ctx.getString(key);
	}

	// ============ 交易核心 ============

	/** 报文请求时间 */
	public Date date() {
		return (Date) get("date");
	}

	public TxnContext date(Date date) {
		put("date", date);
		return this;
	}

	/** 平台与 POS 通讯的 NACChannel 对象 */
	public ISOSource source() {
		return (ISOSource) get("source");
	}

	public TxnContext source(ISOSource source) {
		put("source", source);
		return this;
	}

	/** POS 请求报文 */
	public ISOMsg request() {
		return (ISOMsg) get("request");
	}

	public TxnContext request(ISOMsg request) {
		put("request", request);
		return this;
	}

	/** POS 上送的交易类型 */
	public Type posMsgType() {
		return (Type) get("posMsgType");
	}

	public TxnContext posMsgType(Type type) {
		put("posMsgType", type);
		return this;
	}

	/** 平台终端信息 */
	public TermInfoBean platformTerm() {
		return (TermInfoBean) get("platformTerm");
	}

	public TxnContext platformTerm(TermInfoBean term) {
		put("platformTerm", term);
		return this;
	}

	/** 订单信息 */
	public BankOrderBean order() {
		return (BankOrderBean) get("order");
	}

	public TxnContext order(BankOrderBean order) {
		put("order", order);
		return this;
	}

	/** 平台生成的订单号（参考号） */
	public String refno() {
		return getString("refno");
	}

	public TxnContext refno(String refno) {
		put("refno", refno);
		return this;
	}

	/** 交易信息 */
	public BankTransBean trans() {
		return (BankTransBean) get("trans");
	}

	public TxnContext trans(BankTransBean trans) {
		put("trans", trans);
		return this;
	}

	/** 原始交易信息（扫码查询、电子签名、电子小票） */
	public BankTransBean orialTrans() {
		return (BankTransBean) get("orialTrans");
	}

	public TxnContext orialTrans(BankTransBean trans) {
		put("orialTrans", trans);
		return this;
	}

	/** POS 上送的第 46 域信息 */
	@SuppressWarnings("unchecked")
	public Map<String, String> posField46() {
		return (Map<String, String>) get("posField46");
	}

	public TxnContext posField46(Map<String, String> param) {
		put("posField46", param);
		return this;
	}

	/** POS 上送的第 51 域信息 */
	@SuppressWarnings("unchecked")
	public Map<String, String> posField51() {
		return (Map<String, String>) get("posField51");
	}

	public TxnContext posField51(Map<String, String> param) {
		put("posField51", param);
		return this;
	}

	// ============ 响应信息 ============

	/** 响应码 */
	public String respCode() {
		return getString("errorCode");
	}

	/** 响应说明 */
	public String respMessage() {
		return getString("errorMsg");
	}

	public TxnContext respInfo(String respCode, String message) {
		put("errorCode", respCode);
		put("errorMsg", message);
		return this;
	}

	// ============ 渠道路由 ============

	/** 商户模式 */
	public int realMerchMode() {
		Object v = get("realMerchMode");
		return v == null ? 0 : ((Integer) v).intValue();
	}

	public TxnContext realMerchMode(int merchMode) {
		put("realMerchMode", merchMode);
		return this;
	}

	/** 渠道信息 */
	public BankChannelBean channelInfo() {
		return (BankChannelBean) get("channelInfo");
	}

	public TxnContext channelInfo(BankChannelBean channel) {
		put("channelInfo", channel);
		return this;
	}

	/** 渠道商户/终端信息 */
	public BankMerchBean channelMerch() {
		return (BankMerchBean) get("channelMerch");
	}

	public TxnContext channelMerch(BankMerchBean merch) {
		put("channelMerch", merch);
		return this;
	}

	/** 渠道响应的实体信息 */
	public ResponseEntity channelResponseEntity() {
		return (ResponseEntity) get("channelResponse");
	}

	public TxnContext channelResponseEntity(ResponseEntity entity) {
		put("channelResponse", entity);
		return this;
	}

	/** 渠道响应的报文信息 */
	public ISOMsg channelResponseMsg() {
		return (ISOMsg) get("response");
	}

	public TxnContext channelResponseMsg(ISOMsg response) {
		put("response", response);
		return this;
	}

	/** 冲正原因码 */
	public String reversalReason() {
		return getString("reversalReason");
	}

	public TxnContext reversalReason(String reasonCode) {
		put("reversalReason", reasonCode);
		return this;
	}

	// ============ 环境参数 ============

	/** 设备 ID */
	public String deviceId() {
		return getString("deviceId");
	}

	/** 用户名 */
	public String username() {
		return getString("userName");
	}

	/** 密码 */
	public String password() {
		return getString("password");
	}

	/** 初始化值 */
	public String initValue() {
		return getString("initValue");
	}

	/**
	 * 一次性设置环境参数（设备 ID、用户名、密码）。
	 *
	 * @param deviceId 设备 ID
	 * @param userName 用户名
	 * @param password 密码
	 * @return 本对象（链式）
	 */
	public TxnContext envParams(String deviceId, String userName, String password) {
		put("deviceId", deviceId);
		put("userName", userName);
		put("password", password);
		return this;
	}

	/**
	 * 从请求报文识别并缓存交易类型。
	 *
	 * @return 本对象（链式）
	 */
	public TxnContext resolvePosMsgType() {
		ISOMsg request = request();
		if (request != null) {
			put("posMsgType", TypeFactory.query(request));
		}
		return this;
	}
}
