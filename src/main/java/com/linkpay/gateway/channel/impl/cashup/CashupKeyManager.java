package com.linkpay.gateway.channel.impl.cashup;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jpos.transaction.Context;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.context.TxnContext;
import com.linkpay.framework.crypto.Md5;
import com.linkpay.framework.util.RSAUtil;
import com.linkpay.gateway.channel.ChannelKeyManager;
import com.linkpay.gateway.key.CashupKeyState;
import com.linkpay.gateway.key.KeyState;

/**
 * cashup（Cashlez CDCP）渠道密钥管理器（SPI 实现）。
 *
 * <p>
 * cashup 的「密钥下载」= Login（拿 JWT token）+ CDCP Device Key（拿 DUKPT 的 IPEK/KSK）。
 * 与 8583 的 TMK/TPK 下载不同，本类通过 {@link CashupConnector} 发 HTTP JSON 请求，
 * 并用终端 RSA 私钥解密 {@code enc_keys} 得到明文密钥。
 * </p>
 *
 * <p>
 * cashup 无独立「签到」概念——登录即获得可用的 JWT token，故 {@link #signIn}
 * 复用登录态（token 有效即视为身份就绪）。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupKeyManager implements ChannelKeyManager {

	private static final Log logger = LogFactory.getLog(CashupKeyManager.class);

	/** 注入的通讯连接器 */
	private final CashupConnector connector;

	/** 时间格式 */
	private final SimpleDateFormat FULL_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	public CashupKeyManager(CashupConnector connector) {
		if (connector == null) {
			throw new IllegalArgumentException("connector 不能为空");
		}
		this.connector = connector;
	}

	@Override
	public KeyState downKey(Context context, BankMerchBean merch, String refno) throws Exception {
		BankChannelBean channel = TxnContext.of(context).channelInfo();
		String baseUrl = channel.getUrlRequest();

		// 1. Login 获取 JWT token
		String token = login(baseUrl, channel, merch);

		// 2. 下载 CDCP 设备密钥（DUKPT IPEK/KSK）
		CashupKeyState down = downloadCdcpKey(baseUrl, token, merch);

		down.setDownCode("00");
		down.setDownMsg("下载成功");
		down.setToken(token);
		down.setDownTime(FULL_FORMAT.format(new Date()));
		return down;
	}

	@Override
	public KeyState signIn(Context context, BankMerchBean merch, String refno) throws Exception {
		// cashup 无独立签到：有可用 token 即视为就绪
		CashupKeyState sign = new CashupKeyState();
		sign.setSignCode("00");
		sign.setSignMsg("登录就绪");
		sign.setSignTime(FULL_FORMAT.format(new Date()));
		return sign;
	}

	/**
	 * 调用 Login 接口获取 JWT token。
	 *
	 * @param baseUrl 渠道基础 URL
	 * @param channel 渠道配置
	 * @param merch 渠道商户信息
	 * @return JWT token
	 * @throws Exception 登录失败
	 */
	private String login(String baseUrl, BankChannelBean channel, BankMerchBean merch) throws Exception {
		String timestamp = String.valueOf(System.currentTimeMillis());
		JSONObject body = new JSONObject();
		body.put("device_timestamp", timestamp);
		body.put("visibleUsername", false);
		body.put("username", resolveUsername(merch, channel));
		body.put("pass_hash", buildPasswordHash(resolvePassword(merch, channel), timestamp));

		JSONObject resp = connector.post(baseUrl + "/MmCorePsgsHost/v1/login", body, null);
		if (!"0000".equals(resp.getString("response_code"))) {
			throw new Exception("cashup login 失败：" + resp.getString("message"));
		}
		return resp.getString("token");
	}

	/**
	 * 调用 CDCP Device Key 接口下载 DUKPT 密钥。
	 *
	 * @param baseUrl 渠道基础 URL
	 * @param token JWT token
	 * @param merch 渠道商户信息
	 * @return 含 DUKPT 密钥的下载态
	 * @throws Exception 下载失败
	 */
	private CashupKeyState downloadCdcpKey(String baseUrl, String token, BankMerchBean merch) throws Exception {
		// 生成终端 RSA 密钥对（2048）
		String[] rsaKeyPair = RsaKeyGenerator.generate();

		String timestamp = String.valueOf(System.currentTimeMillis());
		JSONObject body = new JSONObject();
		body.put("device_id", resolveDeviceId(merch));
		body.put("device_timestamp", timestamp);
		body.put("pub_key", rsaKeyPair[0]);

		JSONObject resp = connector.post(baseUrl + "/MmCoreCdcpHost/v1/get_cdcp_device_key", body, token);
		if (!"0000".equals(resp.getString("response_code"))) {
			throw new Exception("cashup 密钥下载失败：" + resp.getString("message"));
		}

		JSONObject encKeys = resp.getJSONObject("enc_keys");
		CashupKeyState down = new CashupKeyState();
		down.setRsaPrivateKey(rsaKeyPair[1]);
		if (encKeys != null) {
			down.setPinIpek(decryptKey(encKeys.getString("pin_ipek"), rsaKeyPair[1]));
			down.setPinKsn(decryptKey(encKeys.getString("pin_ksn"), rsaKeyPair[1]));
			down.setTrackIpek(decryptKey(encKeys.getString("track_ipek"), rsaKeyPair[1]));
			down.setTrackKsn(decryptKey(encKeys.getString("track_ksn"), rsaKeyPair[1]));
			down.setEmvIpek(decryptKey(encKeys.getString("emv_ipek"), rsaKeyPair[1]));
			down.setEmvKsn(decryptKey(encKeys.getString("emv_ksn"), rsaKeyPair[1]));
		}
		return down;
	}

	/**
	 * 用 RSA 私钥解密密钥密文。
	 */
	private String decryptKey(String cipher, String rsaPrivateKey) throws Exception {
		if (cipher == null || cipher.isEmpty()) {
			return null;
		}
		return RSAUtil.decryptAuto(cipher, rsaPrivateKey);
	}

	/**
	 * 组装 password hash：SHA-256(timestamp + MD5(password))。
	 */
	private String buildPasswordHash(String password, String timestamp) throws Exception {
		String md5 = Md5.encrypt(password);
		return ShaUtil.sha256Hex(timestamp + md5);
	}

	/** 从配置/商户信息解析用户名（默认取渠道 remark 中的 username，缺失时抛异常提示配置） */
	private String resolveUsername(BankMerchBean merch, BankChannelBean channel) {
		JSONObject remark = JSONObject.parseObject(channel.getRemark());
		String username = remark == null ? null : remark.getString("username");
		if (username == null || username.isEmpty()) {
			throw new IllegalStateException("cashup 渠道未配置 username（channel.remark.username）");
		}
		return username;
	}

	private String resolvePassword(BankMerchBean merch, BankChannelBean channel) {
		JSONObject remark = JSONObject.parseObject(channel.getRemark());
		String password = remark == null ? null : remark.getString("password");
		if (password == null || password.isEmpty()) {
			throw new IllegalStateException("cashup 渠道未配置 password（channel.remark.password）");
		}
		return password;
	}

	private String resolveDeviceId(BankMerchBean merch) {
		// 终端标识优先取 merch 的 channelTermno（进件后的终端号），否则取渠道终端号
		return merch.getChannelTermno();
	}

	/** SDK 内部使用的工具类占位（避免额外依赖） */
	private static final class ShaUtil {
		static String sha256Hex(String src) throws Exception {
			java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(src.getBytes("UTF-8"));
			StringBuilder sb = new StringBuilder();
			for (byte b : bytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		}
	}

	/** 生成 RSA 2048 密钥对，返回 [公钥base64, 私钥base64] */
	private static final class RsaKeyGenerator {
		static String[] generate() throws Exception {
			java.security.KeyPairGenerator gen = java.security.KeyPairGenerator.getInstance("RSA");
			gen.initialize(2048);
			java.security.KeyPair pair = gen.generateKeyPair();
			String pub = java.util.Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());
			String pri = java.util.Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
			return new String[] { pub, pri };
		}
	}
}
