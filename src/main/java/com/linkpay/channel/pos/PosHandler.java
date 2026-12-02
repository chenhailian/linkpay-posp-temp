package com.linkpay.channel.pos;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.linkpay.channel.field.impl.Field57;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.abs.AbstractHandler;
import com.linkpay.channel.field.FieldInter;
import com.linkpay.channel.field.impl.Field46;
import com.linkpay.channel.field.impl.Field51;
import com.linkpay.channel.field.impl.FieldA2;

/**
 * POS机上送报文以及响应报文给POS机的处理器
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-20 上午10:39:06
 */
public class PosHandler extends AbstractHandler {

	/**
	 * 46域的A2子域信息(设备信息)
	 */
	private static FieldA2 fieldA2Inter;
	/**
	 * 46域全部的子域信息<br/>
	 * 注意事项：<br/>
	 * 1.目前主要使用了其中A2子域。对于动联的POS机，会额外上送A7属性。<br/>
	 * 2.A3-A4已被51域代替<br/>
	 * 3.A5-A6已被62域代替<br/>
	 */
	private static Field46 field46Inter;
	/**
	 * 51域的子域信息
	 */
	private static Field51 field51Inter;
	/**
	 * 57域的子域信息
	 */
	private static Field57 field57Inter;

	static {
		Map<String, String> field46Desc = new HashMap<String, String>();
		field46Desc.put("A1", "SM算法加密PIN数据");
		field46Desc.put("A2", "终端硬件序列号及密文数据");
		field46Desc.put("A3", "扫码付信息域");
		field46Desc.put("A4", "扫码付付款凭证码");
		field46Desc.put("A5", "经度信息");
		field46Desc.put("A6", "纬度信息");
		field46Desc.put("A7", "终端入网认证编号");
		field46Inter = new Field46(field46Desc);

		Map<String, String> fieldA2Desc = new HashMap<String, String>();
		fieldA2Desc.put("01", "设备类型");
		fieldA2Desc.put("02", "终端硬件序列号");
		fieldA2Desc.put("03", "加密随机因子");
		fieldA2Desc.put("04", "硬件序列号密文数据");
		fieldA2Desc.put("05", "应用程序版本号");
		fieldA2Desc.put("06", "设备名称");
		fieldA2Inter = new FieldA2(fieldA2Desc);

		Map<String, String> field51Desc = new HashMap<String, String>();
		field51Desc.put("DF01", "设备SN");
		field51Desc.put("DF02", "TUSN");
		field51Desc.put("DF03", "订单号");
		field51Desc.put("DF04", "二维码商户名称");
		field51Desc.put("DF05", "静态二维码URL");
		field51Desc.put("DF06", "静态二维码备注信息");
		field51Desc.put("DF07", "二维码被扫授权码");
		field51Desc.put("DF08", "设备版本号");
		field51Desc.put("DF09", "交易类型");
		field51Desc.put("DF10", "设备名称");
		field51Desc.put("DF11", "应用版本");
		field51Desc.put("DF20", "补充认证标识");
		field51Desc.put("DF21", "补充认证地址");
		field51Desc.put("DF22", "认证标题");
		field51Desc.put("DF23", "信息管理");
		field51Desc.put("DF24", "提示信息");
		field51Desc.put("DF25", "国家代码"); // 中国：CN；美国：US；印尼：ID；泰国：TH；菲律宾：PH；越南：VN；马来西亚：MY
		field51Desc.put("DF26", "货币符号"); // IDR/Rp(印尼货币)， USD/$(美元)………（默认是Rp)
		field51Desc.put("DF27", "支持小数点模式"); // 0:无小数点（元模式），2: 两位小数点（分模式）、（默认是2-分模式）
		field51Desc.put("DF28", "语言");
		field51Desc.put("DF30", "POSP服务器更新标识");
		field51Desc.put("DF31", "POSP服务器IP");
		field51Desc.put("DF32", "POSP服务器端口号");
		field51Desc.put("DF33", "是否强制使用联机PIN");
		field51Desc.put("DF34", "交易允许的最小金额");
		field51Desc.put("DF35", "最大交易笔数限制");
		field51Desc.put("DF36", "终端交易属性");
		field51Desc.put("DF37", "冲正次数"); // 3:默认冲正3次
		field51Desc.put("DF40", "ERS是否启用");
		field51Desc.put("DF41", "是否启用签名板");
		field51Desc.put("DF42", "是否强制签名");
		field51Desc.put("DF43", "是否启用SSL");
		field51Desc.put("DF44", "ERS服务器IP");
		field51Desc.put("DF45", "ERS服务器端口号");
		field51Desc.put("DF46", "ERS Client ID");
		field51Desc.put("DF47", "ERS Client Secret");
		field51Desc.put("DF50", "TMS服务器地址更新标志");
		field51Desc.put("DF51", "TMS服务器域名或IP");
		field51Desc.put("DF52", "TMS服务器端口");

		/**
		 * DF60	撤销是否启用输主管密码			1:启用，0:不启用(默认启用密码123456)
		 * DF61	撤销是否启用输入PIN密码			1:启用，0:不启用
		 * DF62	撤销是否启用刷卡			1:启用，0:不启用
		 * DF63	撤销是否启用签名			1:启用，0:不启用
		 * DF65	退货是否启用输主管密码			1:启用，0:不启用(默认启用密码123456)
		 * DF66	退货是否启用输入PIN密码			1:启用，0:不启用
		 * DF61	撤销是否启用输入密码			1:启用，0:不启用
		 * DF67	退货是否启用签名			1:启用，0:不启用
		 */
		field51Desc.put("DF60", "撤销是否启用输主管密码");
		field51Desc.put("DF61", "撤销是否启用输入PIN密码");
		field51Desc.put("DF62", "撤销是否启用刷卡");
		field51Desc.put("DF63", "撤销是否启用签名");
		field51Desc.put("DF65", "退货是否启用输主管密码");
		field51Desc.put("DF66", "退货是否启用输入PIN密码");
		field51Desc.put("DF67", "退货是否启用签名");


		field51Desc.put("DF70", "CDM ENABLE");
		field51Desc.put("DF71", "CDM URL");
		field51Desc.put("DF72", "CDM APPID");
		field51Desc.put("DF73", "CDM APPKEY");


		field51Inter = new Field51(StandardCharsets.UTF_8, field51Desc);

		Map<String, String> field57Desc = new HashMap<String, String>();
		field57Desc.put("EF01", "渠道商户号");
		field57Desc.put("EF02", "渠道终端号");
		field57Desc.put("EF03", "渠道商户名称");
		field57Desc.put("EF04", "渠道商户地址1");
		field57Desc.put("EF05", "渠道商户地址2");
		field57Desc.put("EF06", "渠道交易日期");
		field57Desc.put("EF07", "渠道交易时间");
		field57Desc.put("EF08", "渠道交易票据号");
		field57Desc.put("EF09", "渠道交易批次号");
		field57Desc.put("EF10", "渠道授权号");
		field57Desc.put("EF11", "渠道参考号");


		field57Inter = new Field57(StandardCharsets.UTF_8, field57Desc);
	}

	/**
	 * 该方法仅做说明，实际当中不会调用。<br/>
	 * 如果是燎原通道，则需要覆盖该方法。<br/>
	 */
	@Override
	public String getAppCode() {
		logger.error("无需调用该方法" + this.getClass().getName() + ".getAppCode()");
		return null;
	}

	/**
	 * 该方法仅做说明，实际当中不会调用。<br/>
	 * 如果是燎原通道，则需要覆盖该方法。<br/>
	 */
	@Override
	public String getName() {
		logger.error("无需调用该方法" + this.getClass().getName() + ".getName()");
		return null;
	}

	@Override
	public String getTpdu() {
		return "6000040000";
	}

	/**
	 * 该方法仅做说明，实际当中不会调用;因为该类不会作为通道使用。<br/>
	 * 如果是燎原通道，则需要覆盖该方法。<br/>
	 */
	@Override
	public String getPacketKey(ISOMsg msg) {
		logger.error("无需调用该方法" + this.getClass().getName() + ".getPacketKey(ISOMsg)");
		return null;
	}

	/**
	 * 解析响应给POS的第43域信息<br/>
	 * 将十六进制格式的交易商户的商户名称转成原始的交易商户的商户名称。<br/>
	 * 格式：<br/>
	 * 一共40字节，不足后面补充空格。<br/>
	 * 注意事项：<br/>
	 * 1.该域仅在消费的时候返回。<br/>
	 * 2.并非所有的消费交易都会返回。<br/>
	 *
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public String parseField43(String value) throws Exception {
		return parseCommonValue(value, encoding(), "商户名称");
	}

	/**
	 * 解析POS上送的46域信息以及响应给POS机的46域的信息<br/>
	 * 注意事项<br/>
	 * 1.信息管理的时候，不会上送46域，但是会返回46域。此时采用普通的通用解析即可。<br/>
	 * 本方法不做处理，由Filter类自行处理<br/>
	 *
	 * @see PosFilter#parseSubField() 2.签到和消费的时候，均会上送该域，用于传递终端的信息。<br/>
	 *      例:<br/>
	 *      [A2][终端硬件序列号及密文数据]<br/>
	 *      [01] [02][设备类型]<br/>
	 *      [02] [00003102722408075503104][终端硬件序列号]<br/>
	 *      [03] [393631373535][加密随机因子]<br/>
	 *      [04] [2817A2ED][硬件序列号密文数据]<br/>
	 *      [05] [V1.0.1 ][应用程序版本号]<br/>
	 * @param value
	 *            十六进制格式的46域信息
	 * @return
	 * @throws Exception
	 */
	public String parseField46(String value) throws Exception {
		Map<String, FieldInter> childMap = new HashMap<String, FieldInter>();
		childMap.put("A2", fieldA2Inter);
		return field46Inter.dumpSubFieldInfo(value, 2, childMap);
	}

	/**
	 * 将字符串中的终端信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 一般只会用到A2子域，包含的A2信息有:<br/>
	 * 01-设备类型<br/>
	 * 02-终端硬件序列号<br/>
	 * 03-加密随机因子<br/>
	 * 04-硬件序列号密文数据<br/>
	 * 05-应用程序版本号<br/>
	 * 06-设备名称<br/>
	 *
	 * @param value
	 *            十六进制的字符串格式的46域信息
	 * @return Map格式的46域信息
	 * @throws Exception
	 */
	public Map<String, String> mapFromF46(String value) throws Exception {
		Map<String, String> result = field46Inter.str2map(value);
		if (result.containsKey("A2")) {
			return fieldA2Inter.str2map(result.get("A2"));
		} else {
			throw new Exception("缺少A2标签");
		}
	}

	/**
	 * 构造上送给渠道的46域信息<br/>
	 * 一般只会用到A2子域，因此本方法会自动带上前缀A2。<br/>
	 * 主要包含的A2信息有:<br/>
	 * 01-设备类型<br/>
	 * 02-终端硬件序列号<br/>
	 * 03-加密随机因子<br/>
	 * 04-硬件序列号密文数据<br/>
	 * 05-应用程序版本号<br/>
	 *
	 * @param param
	 *            Map格式的46域信息
	 * @return 十六进制格式的字符串的46域信息
	 * @throws Exception
	 */
	public String buildField46(Map<String, String> param) throws Exception {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			byte[] a2byte = fieldA2Inter.map2byte(param);
			String length = ISOUtil.padleft(String.valueOf(a2byte.length), 3, '0');
			baos.write("A2".getBytes());
			baos.write(length.getBytes());
			baos.write(a2byte);
			return ISOUtil.byte2hex(baos.toByteArray());
		} catch (Exception e) {
			throw e;
		} finally {
			baos.close();
			baos = null;
		}
	}

	/**
	 * 解析POS上送的51域信息以及响应给POS机的51域的信息<br/>
	 * 注意事项<br/>
	 * 1.全部的POS接口均会上送和返回该域。<br/>
	 * 2.该域用来保存POS机交易的机身号和交易的订单号等其他交易相关的信息。<br/>
	 *
	 * @param value
	 *            十六进制格式的51域信息
	 * @return
	 * @throws Exception
	 */
	public String parseField51(String value) throws Exception {
		return field51Inter.dump(value);
	}

	/**
	 * 将字符串中的终端信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 51域包含的信息有：<br/>
	 * DF01-设备SN<br/>
	 * DF02-TUSN<br/>
	 * DF03-订单号<br/>
	 * DF04-电子签购单URL<br/>
	 * DF05-二维码支付聚合码URL<br/>
	 * DF06-请求标识(签到下发,其他报文请求带上送签到下发的参数)<br/>
	 * DF07-二维码被扫授权码<br/>
	 * DF08-设备版本号<br/>
	 * DF09-交易类型(2-银联二维码,3-微信,4-支付宝,5-未扫码,6-融钱包)<br/>
	 * DF20-补充认证标识<br/>
	 * 注意事项:<br/>
	 * 1.主密钥和签到上送0,返回的标识说明如下:<br/>
	 * 如果返回0，代表非强制显示(处理方式展示二维码和提示信息,取消或确认都进入首页)<br/>
	 * 如果返回1，代表强制显示(处理方式展示二维码和提示信息,取消或确人均返回登录页面)<br/>
	 * 2.主密钥返回直接展示，此时属于主密钥下载失败<br/>
	 * DF21-补充认证地址(生成二维码)<br/>
	 * DF22-认证标题<br/>
	 * DF23-信息管理<br/>
	 * DF24-提示信息<br/>
	 *
	 * @param value
	 *            十六进制格式的51域信息
	 * @return Map格式的51域信息
	 * @throws Exception
	 */
	public Map<String, String> mapFromF51(String field51) throws Exception {
		return field51Inter.str2map(field51);
	}

	/**
	 * 构造上送给渠道的51域信息<br/>
	 * 51域包含的信息有：<br/>
	 * DF01-设备SN<br/>
	 * DF02-TUSN<br/>
	 * DF03-订单号<br/>
	 * DF04-电子签购单URL<br/>
	 * DF05-二维码支付聚合码URL<br/>
	 * DF06-请求标识(签到下发,其他报文请求带上送签到下发的参数)<br/>
	 * DF07-二维码被扫授权码<br/>
	 * DF08-设备版本号<br/>
	 * DF09-交易类型(2-银联二维码,3-微信,4-支付宝,5-未扫码,6-融钱包)<br/>
	 * DF20-补充认证标识<br/>
	 * 注意事项:<br/>
	 * 1.主密钥和签到上送0,返回的标识说明如下:<br/>
	 * 如果返回0，代表非强制显示(处理方式展示二维码和提示信息,取消或确认都进入首页)<br/>
	 * 如果返回1，代表强制显示(处理方式展示二维码和提示信息,取消或确人均返回登录页面)<br/>
	 * 2.主密钥返回直接展示，此时属于主密钥下载失败<br/>
	 * DF21-补充认证地址(生成二维码)<br/>
	 * DF22-认证标题<br/>
	 * DF23-信息管理<br/>
	 * DF24-提示信息<br/>
	 *
	 * @param param
	 *            Map格式的51域信息
	 * @return 字节数组格式的51域信息
	 */
	public byte[] buildField51(Map<String, String> param) throws Exception {
		return field51Inter.map2byte(param);
	}

	/**
	 * 解析响应给POS的第57域信息<br/>
	 * EF01 渠道商户号，
	 * EF02 渠道终端号，
	 * EF03 渠道商户名称，
	 * EF04 渠道商户地址1，
	 * EF05 渠道商户地址2。<br/>
	 * 格式：<br/>
	 * 商户号|商户全称<br/>
	 * 注意事项：<br/>
	 * 1.中有在消费的时候返回这些信息给ERS使用。<br/>
	 *
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public String parseField57(String value) throws Exception {
//		return parseCommonValue(value, encoding(), "商户信息");
		return field57Inter.dump(value);
	}

	public Map<String, String> mapFromF57(String field51) throws Exception {
		return field57Inter.str2map(field51);
	}

	/**
	 * 构造下发给POS的57域信息<br/>
	 * @return 字节数组格式的51域信息
	 */
	public byte[] buildField57(Map<String, String> param) throws Exception {
		return field57Inter.map2byte(param);
	}

	/**
	 * 测试方法
	 *
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
//		PosHandler handler = new PosHandler();
//		String field46 = "41323037323031303032303230323032333030303033313032373232343035303137363030303231303330303600000000000030343030383332394246464139303530303856312E302E315432";
//		System.out.println(handler.parseField46(field46));
//		System.out.println(handler.mapFromF46(field46));
//		System.out.println(handler.buildField46(handler.mapFromF46(field46)));
	}
}
