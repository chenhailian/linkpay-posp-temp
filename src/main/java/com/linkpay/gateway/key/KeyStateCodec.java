package com.linkpay.gateway.key;

import com.alibaba.fastjson2.JSONObject;

/**
 * 密钥态编解码器：{@link KeyState} ↔ remark JSON 字符串 的双向转换。
 *
 * <p>
 * 字段名与存量 {@code BankMerchBean.remark} / {@code TermInfoBean.remark} 中的
 * {@code down}/{@code sign} JSON 结构严格一致，保证新旧数据无损互转，
 * 使「强类型密钥态」能在不迁移存量数据的前提下逐步接入。
 * </p>
 *
 * <p>
 * remark 的顶层结构为 {@code { "down": {...}, "sign": {...}, ...其它业务字段... }}，
 * 本编解码器仅读写 {@code down} 与 {@code sign} 两个密钥态分支，其余字段保持不动，
 * 以 {@link #decode(JSONObject)} / {@link #encode(JSONObject, KeyState)} 在调用方透传完整 remark。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public final class KeyStateCodec {

	private KeyStateCodec() {
	}

	/**
	 * 从 remark JSON 对象中解析密钥态。
	 *
	 * @param remark remark 完整 JSON（可为 null）
	 * @return 密钥态；若 remark 无任何密钥信息则返回全空 KeyState
	 */
	public static KeyState decode(JSONObject remark) {
		KeyState ks = new KeyState();
		if (remark == null) {
			return ks;
		}

		JSONObject down = remark.getJSONObject("down");
		if (down != null) {
			ks.setDownCode(down.getString("code"));
			ks.setDownMsg(down.getString("msg"));
			ks.setDownSn(down.getString("sn"));
			ks.setTmk(down.getString("tmk"));
			ks.setTrack(down.getString("track"));
			ks.setToken(down.getString("token"));
			ks.setHitfrom(down.getString("hitfrom"));
			ks.setDownTime(down.getString("time"));
		}

		JSONObject sign = remark.getJSONObject("sign");
		if (sign != null) {
			ks.setSignCode(sign.getString("code"));
			ks.setSignMsg(sign.getString("msg"));
			ks.setSignSn(sign.getString("sn"));
			ks.setTpk(sign.getString("tpk"));
			ks.setTak(sign.getString("tak"));
			ks.setTek(sign.getString("tek"));
			ks.setTpkcv(Boolean.TRUE.equals(sign.getBoolean("tpkcv")));
			ks.setTakcv(Boolean.TRUE.equals(sign.getBoolean("takcv")));
			ks.setTekcv(Boolean.TRUE.equals(sign.getBoolean("tekcv")));
			ks.setBatchno(sign.getString("batchno"));
			ks.setTraceno(sign.getString("traceno"));
			ks.setSignTime(sign.getString("time"));
		}
		return ks;
	}

	/**
	 * 将密钥态写回 remark JSON 对象（就地更新 {@code down}/{@code sign} 两个分支）。
	 *
	 * @param remark remark 完整 JSON（可为 null，null 时新建）
	 * @param ks     密钥态
	 * @return 更新后的 remark JSON 对象
	 */
	public static JSONObject encode(JSONObject remark, KeyState ks) {
		JSONObject target = remark == null ? new JSONObject() : remark;
		target.put("down", buildDown(ks));
		target.put("sign", buildSign(ks));
		return target;
	}

	private static JSONObject buildDown(KeyState ks) {
		JSONObject down = new JSONObject();
		down.put("code", ks.getDownCode());
		down.put("msg", ks.getDownMsg());
		down.put("sn", ks.getDownSn());
		down.put("tmk", ks.getTmk());
		down.put("track", ks.getTrack());
		if (ks.getToken() != null) {
			down.put("token", ks.getToken());
		}
		if (ks.getHitfrom() != null) {
			down.put("hitfrom", ks.getHitfrom());
		}
		down.put("time", ks.getDownTime());
		return down;
	}

	private static JSONObject buildSign(KeyState ks) {
		JSONObject sign = new JSONObject();
		sign.put("code", ks.getSignCode());
		sign.put("msg", ks.getSignMsg());
		sign.put("sn", ks.getSignSn());
		sign.put("tpk", ks.getTpk());
		sign.put("tak", ks.getTak());
		sign.put("tek", ks.getTek());
		sign.put("tpkcv", ks.isTpkcv());
		sign.put("takcv", ks.isTakcv());
		sign.put("tekcv", ks.isTekcv());
		sign.put("batchno", ks.getBatchno());
		sign.put("traceno", ks.getTraceno());
		sign.put("time", ks.getSignTime());
		return sign;
	}
}
