package com.linkpay.gateway.key;

/**
 * cashup（Cashlez CDCP）渠道密钥态（强类型领域对象）。
 *
 * <p>
 * cashup 的密钥体系与 8583 渠道（TMK/TPK/TAK/TEK 的 3DES 体系）不同，
 * 采用 <b>JWT Token 鉴权 + RSA 信封加密 + DUKPT(IPEK/KSK)</b>。
 * </p>
 *
 * <p>
 * 为兼容 {@link ChannelKeyManager} 的统一密钥编排（download/signIn 均返回 {@link KeyState}），
 * 本类<b>继承</b> {@link KeyState} 以复用其下载态通用字段（downCode/downMsg/token/hitfrom 等），
 * 并在此之上声明 cashup 专属的 DUKPT 密钥字段。字段命名与 8583 的 tmk/tpk/tak 完全分离，
 * 各自表达各自的密钥体系，互不混用。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class CashupKeyState extends KeyState {

	/** 终端标识（device_id） */
	private String deviceId;
	/** 终端 RSA 私钥（PEM） */
	private String rsaPrivateKey;
	/** PIN 初始加密密钥 */
	private String pinIpek;
	/** PIN 密钥序号 */
	private String pinKsn;
	/** 磁道2 初始加密密钥 */
	private String trackIpek;
	/** 磁道2 密钥序号 */
	private String trackKsn;
	/** EMV 初始加密密钥 */
	private String emvIpek;
	/** EMV 密钥序号 */
	private String emvKsn;

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getRsaPrivateKey() {
		return rsaPrivateKey;
	}

	public void setRsaPrivateKey(String rsaPrivateKey) {
		this.rsaPrivateKey = rsaPrivateKey;
	}

	public String getPinIpek() {
		return pinIpek;
	}

	public void setPinIpek(String pinIpek) {
		this.pinIpek = pinIpek;
	}

	public String getPinKsn() {
		return pinKsn;
	}

	public void setPinKsn(String pinKsn) {
		this.pinKsn = pinKsn;
	}

	public String getTrackIpek() {
		return trackIpek;
	}

	public void setTrackIpek(String trackIpek) {
		this.trackIpek = trackIpek;
	}

	public String getTrackKsn() {
		return trackKsn;
	}

	public void setTrackKsn(String trackKsn) {
		this.trackKsn = trackKsn;
	}

	public String getEmvIpek() {
		return emvIpek;
	}

	public void setEmvIpek(String emvIpek) {
		this.emvIpek = emvIpek;
	}

	public String getEmvKsn() {
		return emvKsn;
	}

	public void setEmvKsn(String emvKsn) {
		this.emvKsn = emvKsn;
	}
}
