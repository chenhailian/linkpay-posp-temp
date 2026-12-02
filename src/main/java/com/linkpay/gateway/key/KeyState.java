package com.linkpay.gateway.key;

/**
 * 终端密钥态（强类型领域对象）。
 *
 * <p>
 * 收拢原先散落在 {@code BankMerchBean.remark} / {@code TermInfoBean.remark}
 * 字符串里的密钥信息，用强类型字段取代「JSONObject 多层嵌套 + 魔法字符串」的松散访问，
 * 消除密钥态字段名的散点污染，并为后续「密钥脱敏存储」提供单一事实来源。
 * </p>
 *
 * <p>
 * 结构上分两部分：主密钥下载态（TMK/磁道密钥）与工作密钥签到态（TPK/TAK/TEK）。
 * 字段名与存量 remark JSON 保持一致，由 {@link KeyStateCodec} 负责双向转换，确保存量数据兼容。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class KeyState {

	// ============ 主密钥下载态（down） ============

	/** 下载结果码（00=成功） */
	private String downCode;
	/** 下载结果说明 */
	private String downMsg;
	/** 终端序列号 */
	private String downSn;
	/** 主密钥明文（hex） */
	private String tmk;
	/** 磁道密钥明文（hex） */
	private String track;
	/** HTTP 渠道令牌 */
	private String token;
	/** HTTP 渠道命中来源 */
	private String hitfrom;
	/** 下载时间 */
	private String downTime;

	// ============ 工作密钥签到态（sign） ============

	/** 签到结果码（00=成功） */
	private String signCode;
	/** 签到结果说明 */
	private String signMsg;
	/** 终端序列号 */
	private String signSn;
	/** 工作密钥 TPK 明文（hex） */
	private String tpk;
	/** 工作密钥 TAK 明文（hex） */
	private String tak;
	/** 工作密钥 TEK 明文（hex） */
	private String tek;
	/** TPK 校验通过标志 */
	private boolean tpkcv;
	/** TAK 校验通过标志 */
	private boolean takcv;
	/** TEK 校验通过标志 */
	private boolean tekcv;
	/** 批次号 */
	private String batchno;
	/** 流水号 */
	private String traceno;
	/** 签到时间 */
	private String signTime;

	// ============ 下载态便捷判断 ============

	/** 是否已完成主密钥下载 */
	public boolean hasDownloaded() {
		return "00".equals(downCode) && tmk != null && !tmk.isEmpty();
	}

	/** 是否已完成签到 */
	public boolean hasSignedIn() {
		return "00".equals(signCode) && tak != null && !tak.isEmpty();
	}

	// ============ getter / setter ============

	public String getDownCode() {
		return downCode;
	}

	public void setDownCode(String downCode) {
		this.downCode = downCode;
	}

	public String getDownMsg() {
		return downMsg;
	}

	public void setDownMsg(String downMsg) {
		this.downMsg = downMsg;
	}

	public String getDownSn() {
		return downSn;
	}

	public void setDownSn(String downSn) {
		this.downSn = downSn;
	}

	public String getTmk() {
		return tmk;
	}

	public void setTmk(String tmk) {
		this.tmk = tmk;
	}

	public String getTrack() {
		return track;
	}

	public void setTrack(String track) {
		this.track = track;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getHitfrom() {
		return hitfrom;
	}

	public void setHitfrom(String hitfrom) {
		this.hitfrom = hitfrom;
	}

	public String getDownTime() {
		return downTime;
	}

	public void setDownTime(String downTime) {
		this.downTime = downTime;
	}

	public String getSignCode() {
		return signCode;
	}

	public void setSignCode(String signCode) {
		this.signCode = signCode;
	}

	public String getSignMsg() {
		return signMsg;
	}

	public void setSignMsg(String signMsg) {
		this.signMsg = signMsg;
	}

	public String getSignSn() {
		return signSn;
	}

	public void setSignSn(String signSn) {
		this.signSn = signSn;
	}

	public String getTpk() {
		return tpk;
	}

	public void setTpk(String tpk) {
		this.tpk = tpk;
	}

	public String getTak() {
		return tak;
	}

	public void setTak(String tak) {
		this.tak = tak;
	}

	public String getTek() {
		return tek;
	}

	public void setTek(String tek) {
		this.tek = tek;
	}

	public boolean isTpkcv() {
		return tpkcv;
	}

	public void setTpkcv(boolean tpkcv) {
		this.tpkcv = tpkcv;
	}

	public boolean isTakcv() {
		return takcv;
	}

	public void setTakcv(boolean takcv) {
		this.takcv = takcv;
	}

	public boolean isTekcv() {
		return tekcv;
	}

	public void setTekcv(boolean tekcv) {
		this.tekcv = tekcv;
	}

	public String getBatchno() {
		return batchno;
	}

	public void setBatchno(String batchno) {
		this.batchno = batchno;
	}

	public String getTraceno() {
		return traceno;
	}

	public void setTraceno(String traceno) {
		this.traceno = traceno;
	}

	public String getSignTime() {
		return signTime;
	}

	public void setSignTime(String signTime) {
		this.signTime = signTime;
	}
}
