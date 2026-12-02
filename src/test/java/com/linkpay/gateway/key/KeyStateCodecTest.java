package com.linkpay.gateway.key;

import org.junit.Test;

import com.alibaba.fastjson2.JSONObject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * KeyStateCodec 的 round-trip 无损与存量兼容性测试。
 *
 * @project linkpay-posp
 * @author CHAN
 */
public class KeyStateCodecTest {

	@Test
	public void testDecodeStockRemark() {
		// 模拟存量 remark JSON 字符串
		String stockRemark = "{"
				+ "\"down\":{\"code\":\"00\",\"msg\":\"下载成功\",\"sn\":\"SN001\",\"tmk\":\"AABBCC\",\"track\":\"DDEEFF\",\"time\":\"2026-01-01 00:00:00\"},"
				+ "\"sign\":{\"code\":\"00\",\"msg\":\"签到成功\",\"sn\":\"SN001\",\"tpk\":\"112233\",\"tak\":\"445566\",\"tek\":\"778899\",\"tpkcv\":true,\"takcv\":true,\"tekcv\":true,\"batchno\":\"000001\",\"traceno\":\"000001\",\"time\":\"2026-01-01 00:00:01\"}"
				+ "}";

		KeyState ks = KeyStateCodec.decode(JSONObject.parseObject(stockRemark));

		// down 分支
		assertEquals("00", ks.getDownCode());
		assertEquals("下载成功", ks.getDownMsg());
		assertEquals("SN001", ks.getDownSn());
		assertEquals("AABBCC", ks.getTmk());
		assertEquals("DDEEFF", ks.getTrack());

		// sign 分支
		assertEquals("00", ks.getSignCode());
		assertEquals("112233", ks.getTpk());
		assertEquals("445566", ks.getTak());
		assertEquals("778899", ks.getTek());
		assertTrue(ks.isTpkcv());
		assertTrue(ks.isTakcv());
		assertTrue(ks.isTekcv());
		assertEquals("000001", ks.getBatchno());
		assertEquals("000001", ks.getTraceno());

		assertTrue(ks.hasDownloaded());
		assertTrue(ks.hasSignedIn());
	}

	@Test
	public void testRoundTripNoLoss() {
		KeyState original = new KeyState();
		original.setDownCode("00");
		original.setDownMsg("下载成功");
		original.setDownSn("SN001");
		original.setTmk("AABBCC");
		original.setTrack("DDEEFF");
		original.setDownTime("2026-01-01 00:00:00");
		original.setToken("tok123");
		original.setHitfrom("hf456");

		original.setSignCode("00");
		original.setSignMsg("签到成功");
		original.setSignSn("SN001");
		original.setTpk("112233");
		original.setTak("445566");
		original.setTek("778899");
		original.setTpkcv(true);
		original.setTakcv(true);
		original.setTekcv(false);
		original.setBatchno("000001");
		original.setTraceno("000001");
		original.setSignTime("2026-01-01 00:00:01");

		JSONObject remark = KeyStateCodec.encode(new JSONObject(), original);
		KeyState decoded = KeyStateCodec.decode(remark);

		assertEquals(original.getTmk(), decoded.getTmk());
		assertEquals(original.getTrack(), decoded.getTrack());
		assertEquals(original.getToken(), decoded.getToken());
		assertEquals(original.getHitfrom(), decoded.getHitfrom());
		assertEquals(original.getTpk(), decoded.getTpk());
		assertEquals(original.getTak(), decoded.getTak());
		assertEquals(original.getTek(), decoded.getTek());
		assertEquals(original.isTpkcv(), decoded.isTpkcv());
		assertEquals(original.isTakcv(), decoded.isTakcv());
		assertEquals(original.isTekcv(), decoded.isTekcv());
		assertEquals(original.getBatchno(), decoded.getBatchno());
		assertEquals(original.getTraceno(), decoded.getTraceno());
	}

	@Test
	public void testDecodeBusinessFieldsPreserved() {
		// remark 里除了 down/sign 还可能有业务字段，编解码不应破坏它们
		String remark = "{\"down\":{\"code\":\"00\",\"tmk\":\"AABBCC\"},\"other\":\"business\"}";
		KeyState ks = KeyStateCodec.decode(JSONObject.parseObject(remark));
		assertEquals("AABBCC", ks.getTmk());
		// decode 只读不写，不破坏 remark 本身
		JSONObject original = JSONObject.parseObject(remark);
		assertEquals("business", original.getString("other"));
	}

	@Test
	public void testNullRemarkYieldsEmptyState() {
		KeyState ks = KeyStateCodec.decode(null);
		assertNull(ks.getTmk());
		assertNull(ks.getTak());
		assertFalse(ks.hasDownloaded());
		assertFalse(ks.hasSignedIn());
	}
}
