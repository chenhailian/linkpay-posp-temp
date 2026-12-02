package com.linkpay.util;

import java.util.Date;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.linkpay.trans.MerchModeEnum;
import org.jpos.core.Configuration;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOSource;
import org.jpos.transaction.Context;

import com.linkpay.actor.ResponseActor;
import com.linkpay.actor.generate.OrderActor;
import com.linkpay.actor.generate.TransActor;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankOrderBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.channel.abs.ResponseEntity;
import com.linkpay.listener.AppListener;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.type.TypeFactory;

/**
 * Content的工具类<br/>
 * 由于put/get后直接使用变量会导致混乱，为了统一管理变量，所以使用此工具类
 *
 * @see org.jpos.transaction.Context
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 上午11:20:01
 */
public class ContextUtil {

	private static String moduleName;
	private static String appVersion;

	/**
	 * 保存报文请求的时间<br/>
	 * 保存的入口见:
	 *
	 * @see AppListener#process(org.jpos.iso.ISOSource, org.jpos.iso.ISOMsg)
	 * @param context
	 * @param date
	 */
	public static void putRequestDate(Context context, Date date) {
		context.put("date", date);
	}

	/**
	 * 获取报文请求的时间<br/>
	 * 应用于创建订单信息、创建交易信息以及响应报文给POS机
	 *
	 * @see OrderActor#prepare(long, java.io.Serializable)
	 * @see TransActor#prepare(long, java.io.Serializable)
	 * @see ResponseActor#buildResponse()
	 * @param context
	 * @return
	 */
	public static Date getRequestDate(Context context) {
		return (Date) context.get("date");
	}

	/**
	 * 保存平台与POS机通讯的NACChannel对象
	 *
	 * @param context
	 * @param source
	 */
	public static void putSource(Context context, ISOSource source) {
		context.put("source", source);
	}

	/**
	 * 获取平台与POS机通讯的NACChannel对象<br/>
	 * 有以下的用途<br/>
	 * 1.响应POS机的请求<br/>
	 * 2.获取POS机的IP地址<br/>
	 *
	 * @see ResponseActor#prepareForAbort(long, java.io.Serializable)
	 * @see AbstractChangJie#buildBasicField51
	 * @param context
	 * @return
	 */
	public static ISOSource getSource(Context context) {
		return (ISOSource) context.get("source");
	}

	/**
	 * 保存POS机请求的报文信息
	 *
	 * @param context
	 * @param request
	 */
	public static void putPosRequestMsg(Context context, ISOMsg request) {
		context.put("request", request);
	}

	/**
	 * 获取POS机请求的报文信息
	 *
	 * @param context
	 */
	public static ISOMsg getPosRequestMsg(Context context) {
		return (ISOMsg) context.get("request");
	}

	/**
	 * 保存POS上送的交易类型
	 *
	 * @param context
	 * @param type
	 */
	public static void putPosMsgType(Context context, ISOMsg request) {
		Type type = TypeFactory.query(request);
		putPosMsgType(context, type);
	}

	/**
	 * 保存POS上送的交易类型
	 *
	 * @param context
	 * @param type
	 */
	public static void putPosMsgType(Context context, Type type) {
		context.put("posMsgType", type);
	}

	/**
	 * 获取POS上送的交易类型
	 *
	 * @param context
	 * @return
	 */
	public static Type getPosMsgType(Context context) {
		return (Type) context.get("posMsgType");
	}

	/**
	 * 保存平台的终端信息
	 *
	 * @param context
	 * @param term
	 */
	public static void putPlatformTerm(Context context, TermInfoBean term) {
		context.put("platformTerm", term);
	}

	/**
	 * 获取平台的终端信息
	 *
	 * @param context
	 * @return
	 */
	public static TermInfoBean getPlatformTerm(Context context) {
		return (TermInfoBean) context.get("platformTerm");
	}

	/**
	 * 保存订单信息<br/>
	 * 所有的交易(包括签到、主密钥下载等)均会保存该订单信息
	 *
	 * @param context
	 * @param order
	 */
	public static void putOrder(Context context, BankOrderBean order) {
		context.put("order", order);
	}

	/**
	 * 获取订单信息
	 *
	 * @param context
	 * @return
	 */
	public static BankOrderBean getOrder(Context context) {
		return (BankOrderBean) context.get("order");
	}

	/**
	 * 保存平台生成的订单号<br/>
	 * 1.该订单号每一次都不一样，即使POS机发起扫码查询，此订单号也不一样。<br/>
	 * 2.不管是签到还是主密钥下载，均会生成该订单号<br/>
	 *
	 * @param context
	 * @param refno
	 */
	public static void putPlatformRefno(Context context, String refno) {
		context.put("refno", refno);
	}

	/**
	 * 获取平台生成的订单号
	 *
	 * @param context
	 * @return
	 */
	public static String getPlatformRefno(Context context) {
		return context.getString("refno");
	}

	/**
	 * 保存交易信息<br/>
	 * 只有刷卡消费和扫码消费才会保存该交易信息
	 *
	 * @param context
	 * @param trans
	 */
	public static void putTrans(Context context, BankTransBean trans) {
		context.put("trans", trans);
	}

	/**
	 * 获取交易信息
	 *
	 * @param context
	 * @return
	 */
	public static BankTransBean getTrans(Context context) {
		return (BankTransBean) context.get("trans");
	}

	/**
	 * 保存交易对应的原始交易信息<br/>
	 * 只有扫码查询、电子签名和电子小票交易的时候才会保存该交易信息
	 *
	 * @param context
	 * @param trans
	 */
	public static void putOrialTrans(Context context, BankTransBean trans) {
		context.put("orialTrans", trans);
	}

	/**
	 * 获取交易对应的原始交易信息
	 *
	 * @param context
	 * @return
	 */
	public static BankTransBean getOrialTrans(Context context) {
		return (BankTransBean) context.get("orialTrans");
	}

	/**
	 * 保存POS上送的第46域的信息<br/>
	 *
	 * @param context
	 * @param param
	 */
	public static void putPosField46(Context context, Map<String, String> param) {
		context.put("posField46", param);
	}

	/**
	 * 获取POS上送的第46域的信息
	 *
	 * @param context
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, String> getPosField46(Context context) {
		return (Map<String, String>) context.get("posField46");
	}

	/**
	 * 保存POS上送的第51域的信息<br/>
	 *
	 * @param context
	 * @param param
	 */
	public static void putPosField51(Context context, Map<String, String> param) {
		context.put("posField51", param);
	}

	/**
	 * 获取POS上送的第51域的信息
	 *
	 * @param context
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, String> getPosField51(Context context) {
		return (Map<String, String>) context.get("posField51");
	}

	/**
	 * 设置返回给POS机的响应码和错误说明
	 *
	 * @param context
	 * @param respCode
	 *            响应码
	 * @param message
	 *            错误说明
	 */
	public static void putRespInfo(Context context, String respCode, String message) {
		context.put("errorCode", respCode);
		context.put("errorMsg", message);
	}

	/**
	 * 设置返回给POS机的响应码和错误说明
	 *
	 * @param context
	 * @param cfg
	 *            配置信息
	 * @param message
	 *            错误说明
	 */
	public static void putRespInfo(Context context, Configuration cfg, String message) {
		context.put("errorCode", cfg.get("error-code"));
		context.put("errorMsg", message);
	}

	/**
	 * 获取响应码
	 *
	 * @param context
	 * @return
	 */
	public static String getRespCode(Context context) {
		return context.getString("errorCode");
	}

	/**
	 * 获取响应说明
	 *
	 * @param context
	 * @return
	 */
	public static String getRespMessage(Context context) {
		return context.getString("errorMsg");
	}

	/**
	 * 保存交易路由所走的渠道信息
	 *
	 * @param context
	 * @param channel
	 */
	public static void putChannelInfo(Context context, BankChannelBean channel) {
		context.put("channelInfo", channel);
	}

	public static void putRealMerchMode(Context context, int merchMode){
		context.put("realMerchMode", merchMode);
	}

	public static int getRealMerchMode(Context context){
		return (int) context.get("realMerchMode");
	}

	/**
	 * 获取交易路由所走的渠道信息
	 *
	 * @param context
	 * @return
	 */
	public static BankChannelBean getChannelInfo(Context context) {
		return (BankChannelBean) context.get("channelInfo");
	}

	/**
	 * 保存交易路由所使用的渠道商户/终端信息
	 *
	 * @param context
	 * @param merch
	 */
	public static void putChannelMerch(Context context, BankMerchBean merch) {
		context.put("channelMerch", merch);
	}

	/**
	 * 获取交易路由所使用的渠道商户/终端信息
	 *
	 * @param context
	 * @return
	 */
	public static BankMerchBean getChannelMerch(Context context) {
		return (BankMerchBean) context.get("channelMerch");
	}

	/**
	 * 保存渠道响应的实体信息
	 *
	 * @param context
	 * @param entity
	 */
	public static void putChannelResponseEntity(Context context, ResponseEntity entity) {
		context.put("channelResponse", entity);
	}

	/**
	 * 获取渠道响应的实体信息
	 *
	 * @param context
	 */
	public static ResponseEntity getChannelResponseEntity(Context context) {
		return (ResponseEntity) context.get("channelResponse");
	}

	/**
	 * 保存渠道响应的报文信息
	 *
	 * @param context
	 * @param response
	 */
	public static void putChannelResponseMsg(Context context, ISOMsg response) {
		context.put("response", response);
	}

	/**
	 * 获取渠道响应的报文信息
	 *
	 * @param context
	 */
	public static ISOMsg getChannelResponseMsg(Context context) {
		return (ISOMsg) context.get("response");
	}

	public static void putDeviceId(Context context, String deviceId){
		context.put("deviceId", deviceId);
	}
	public static String getDeviceId(Context context){
		return context.getString("deviceId");
	}

	public static void putUsername(Context context, String userName){
		context.put("userName", userName);
	}
	public static String getUsername(Context context){
		return context.getString("userName");
	}

	public static void putPassword(Context context, String password){
		context.put("password", password);
	}
	public static String getPassword(Context context){
		return context.getString("password");
	}

	public static void putInitValue(Context context, String initValue){
		context.put("initValue", initValue);
	}
	public static String getInitValue(Context context){
		return context.getString("initValue");
	}


	public static void putEnvParams(Context context, String deviceId, String userName, String password){
		putUsername(context, userName);
		putPassword(context, password);
		putDeviceId(context, deviceId);
		return;
	}

	/**
	 * 保存冲正原因码<br/>
	 * 冲正交易39域的原因码
	 *
	 * @param context
	 * @param reasonCode
	 */
	public static void putReversalReason(Context context, String reasonCode) {
		context.put("reversalReason", reasonCode);
	}

	/**
	 * 获取冲正原因码
	 *
	 * @param context
	 * @return
	 */
	public static String getReversalReason(Context context) {
		return context.getString("reversalReason");
	}


	public static void putModuleName(String moduleName){
		ContextUtil.moduleName = moduleName;
	}
	public static String getModuleName(){
		return ContextUtil.moduleName;
	}

	public static void putAppVersion(String appVersion){
		ContextUtil.appVersion = appVersion;
	}
	public static String getAppVersion(){
		return ContextUtil.appVersion;
	}
}
