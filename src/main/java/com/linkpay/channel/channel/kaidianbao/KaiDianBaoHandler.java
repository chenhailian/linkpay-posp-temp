package com.linkpay.channel.channel.kaidianbao;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;

import com.linkpay.channel.abs.AbstractHandler;
import com.linkpay.channel.field.FieldInter;
import com.linkpay.channel.field.impl.Field46;
import com.linkpay.channel.field.impl.Field48;
import com.linkpay.channel.field.impl.Field62;
import com.linkpay.channel.field.impl.FieldPi;

/**
 * 开店宝报文的处理器
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-21 上午12:54:14
 */
public class KaiDianBaoHandler extends AbstractHandler {

	/**
	 * 46域的子域信息
	 */
	private static Field46 field46Inter;
	/**
	 * 46域的PI子域信息(设备信息)
	 */
	private static FieldPi fieldPiInter;
	/**
	 * 48域的子域信息(扫码的交易信息)
	 */
	private static Field48 field48Inter;
	/**
	 * 62域的子域信息(定位信息)
	 */
	private static Field62 field62Inter;

	static {
		Map<String, String> field46Desc = new HashMap<String, String>();
		field46Desc.put("PI", "终端信息");
		field46Inter = new Field46(field46Desc);

		Map<String, String> fieldPiDesc = new HashMap<String, String>();
		fieldPiDesc.put("01", "经度");
		fieldPiDesc.put("02", "纬度");
		fieldPiDesc.put("03", "终端入网认证编号");
		fieldPiDesc.put("04", "设备类型");
		fieldPiDesc.put("05", "终端序列号");
		fieldPiDesc.put("06", "加密随机因子");
		fieldPiDesc.put("07", "硬件序列号密文数据");
		fieldPiDesc.put("08", "应用程序版本号");
		fieldPiInter = new FieldPi(fieldPiDesc);

		Map<String, String> field48Desc = new HashMap<String, String>();
		field48Desc.put("C1", "交易渠道");
		field48Desc.put("C2", "客户端请求流水号");
		field48Desc.put("C3", "支付授权码");
		field48Desc.put("C4", "商户订单标题");
		field48Inter = new Field48(field48Desc);

		Map<String, String> field62Desc = new HashMap<String, String>();
		field62Desc.put("FF02", "POS基站信息");
		field62Desc.put("FF03", "POS交易IP和端口");
		field62Desc.put("FF04", "押金交易活动编号ID");
		field62Desc.put("FF05", "人脸识别交易卡号");
		field62Desc.put("FF06", "产商编号");
		field62Desc.put("FF07", "终端型号");
		field62Desc.put("FF08", "IMEI");
		field62Desc.put("FF09", "IMSI上网卡卡码");
		field62Desc.put("FF10", "项目组名称");
		field62Desc.put("FF11", "软件版本");
		field62Desc.put("FF12", "固件版本");
		field62Desc.put("FF13", "参数版本");
		field62Desc.put("FF14", "POS基站信息二");
		field62Desc.put("FF15", "POS基站信息三");
		field62Desc.put("FF16", "终端进件标识");
		field62Desc.put("FF17", "进件状态枚举");
		field62Desc.put("FF18", "任务编号");
		field62Desc.put("FF19", "APP下载地址和提示(用&&拼接)");
		field62Desc.put("FF20", "刷脸提额地址和提示(用&&拼接)");
		field62Desc.put("FF21", "理财POS协议号");
		field62Desc.put("FF22", "银联分期交易开关");
		field62Inter = new Field62(field62Desc);
	}

	/**
	 * 获取开店宝渠道的应用代码
	 */
	@Override
	public String getAppCode() {
		return "KDB";
	}

	/**
	 * 获取开店宝渠道的名称
	 */
	@Override
	public String getName() {
		return "开店宝";
	}

	@Override
	public String getTpdu() {
		return "6000030000";
	}

	/**
	 * 获取燎原渠道的报文唯一标识。<br/>
	 * 由于开店宝通道不会改变报文头，所以，直接使用报文头的第2域作为匹配原报文的标识
	 */
	@Override
	public String getPacketKey(ISOMsg msg) {
		String header = ISOUtil.byte2hex(msg.getHeader());
		return header.substring(10);
	}

	/**
	 * 解析POS上送的46域信息以及响应给POS机的46域的信息<br/>
	 * 该方法用于自动识别前面是否带有PI(十六进制为0x50,0x49)前缀<br/>
	 * 注意事项<br/>
	 * 1.签到和主密钥下载的时候，没有PI前缀，而是直接使用PI的子域信息(主要是04-08的属性)<br/>
	 * 例:<br/>
	 * [04] [02][设备类型]<br/>
	 * [05] [00003202W2625950000005][终端序列号]<br/>
	 * [08] [V0.0.5.0][应用程序版本号]<br/>
	 * 2.消费和聚合消费的时候，前面必须带有PI前缀。<br/>
	 * 例:<br/>
	 * [PI][终端信息]<br/>
	 * [04] [02][设备类型]<br/>
	 * [05] [00003202W2625950000005][终端序列号]<br/>
	 * [08] [V0.0.5.0][应用程序版本号]<br/>
	 * 3.聚合查询和电子签名的时候，没有该域信息。<br/>
	 *
	 * @param value
	 *            十六进制格式的46域信息
	 * @return
	 * @throws Exception
	 */
	public String parseField46(String value) throws Exception {
		// PI对应的十六进制为0x50,0x49
		return parseField46(value, value.startsWith("5049"));
	}

	/**
	 * 解析POS上送的46域信息以及响应给POS机的46域的信息<br/>
	 * 该方法用于手工指定是否带有PI(十六进制为0x50,0x49)前缀<br/>
	 * 注意事项<br/>
	 * 1.签到和主密钥下载的时候，没有PI前缀，而是直接使用PI的子域信息(主要是04-08的属性)<br/>
	 * 例:<br/>
	 * [04] [02][设备类型]<br/>
	 * [05] [00003202W2625950000005][终端序列号]<br/>
	 * [08] [V0.0.5.0][应用程序版本号]<br/>
	 * 2.消费和聚合消费的时候，前面必须带有PI前缀。<br/>
	 * 例:<br/>
	 * [PI][终端信息]<br/>
	 * [04] [02][设备类型]<br/>
	 * [05] [00003202W2625950000005][终端序列号]<br/>
	 * [08] [V0.0.5.0][应用程序版本号]<br/>
	 * 3.聚合查询和电子签名的时候，没有该域信息。<br/>
	 *
	 * @param value
	 *            十六进制格式的46域信息
	 * @param containPrefix
	 *            前缀<br/>
	 *            签到和主密钥下载的时候，无需前缀<br/>
	 *            刷卡消费和扫码交易的时候，带有前缀PI<br/>
	 * @return
	 * @throws Exception
	 */
	public String parseField46(String value, boolean containPrefix) throws Exception {
		if (containPrefix) {
			Map<String, FieldInter> childMap = new HashMap<String, FieldInter>();
			childMap.put("PI", fieldPiInter);
			return field46Inter.dumpSubFieldInfo(value, 2, childMap);
		} else {
			return fieldPiInter.dump(value);
		}
	}

	/**
	 * 将字符串中的终端信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 该方法用于自动识别前面是否带有PI(十六进制为0x50,0x49)前缀<br/>
	 * 包含的A2信息有:<br/>
	 * 01-经度(非必须)<br/>
	 * 02-纬度(非必须)<br/>
	 * 03-终端入网认证编号(非必须)<br/>
	 * 04-设备类型<br/>
	 * 05-终端序列号<br/>
	 * 06-加密随机因子(非必须)<br/>
	 * 07-硬件序列号密文数据(非必须)<br/>
	 * 08-经度应用程序版本号<br/>
	 *
	 * @param value
	 *            十六进制格式的46域信息
	 * @return
	 * @throws Exception
	 */
	public Map<String, String> mapFromF46(String value) throws Exception {
		// PI对应的十六进制为0x50,0x49
		return mapFromF46(value, value.startsWith("5049"));
	}

	/**
	 * 将字符串中的终端信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 该方法用于手工指定是否带有PI(十六进制为0x50,0x49)前缀<br/>
	 * 包含的A2信息有:<br/>
	 * 01-经度(非必须)<br/>
	 * 02-纬度(非必须)<br/>
	 * 03-终端入网认证编号(非必须)<br/>
	 * 04-设备类型<br/>
	 * 05-终端序列号<br/>
	 * 06-加密随机因子(非必须)<br/>
	 * 07-硬件序列号密文数据(非必须)<br/>
	 * 08-经度应用程序版本号<br/>
	 *
	 * @param value
	 *            十六进制格式的46域信息
	 * @param containPrefix
	 *            前缀<br/>
	 *            签到和主密钥下载的时候，无需前缀<br/>
	 *            刷卡消费和扫码交易的时候，带有前缀PI<br/>
	 * @return
	 * @throws Exception
	 */
	public Map<String, String> mapFromF46(String value, boolean containPrefix) throws Exception {
		if (containPrefix) {
			Map<String, String> result = field46Inter.str2map(value);
			if (result.containsKey("PI")) {
				return fieldPiInter.str2map(result.get("PI"));
			} else {
				throw new Exception("缺少PI标签");
			}
		} else {
			return fieldPiInter.str2map(value);
		}
	}

	/**
	 * 构造上送给渠道的46域信息<br/>
	 * 主密钥下载和签到的时候不会带有PI前缀，刷卡消费和扫码消费的时候才会带有PI前缀。<br/>
	 * 主要包含的信息有:<br/>
	 * 01-经度<br/>
	 * 02-纬度<br/>
	 * 03-终端入网认证编号<br/>
	 * 04-设备类型(02-传统 POS,03-mPOS,04-智能 POS)<br/>
	 * 05-终端序列号(厂商编号+型号+自定义)<br/>
	 * 06-加密随机因子<br/>
	 * 07-硬件序列号密文数据<br/>
	 * 08-应用程序版本号<br/>
	 *
	 * @param param
	 *            Map格式的46域信息
	 * @param containPrefix
	 *            前缀<br/>
	 *            签到和主密钥下载的时候，无需前缀<br/>
	 *            刷卡消费和扫码交易的时候，带有前缀PI<br/>
	 * @return 字符串格式的46域信息
	 * @throws Exception
	 */
	public String buildField46(Map<String, String> param, boolean containPrefix) throws Exception {
		if (containPrefix) {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				byte[] a2byte = fieldPiInter.map2byte(param);
				String length = ISOUtil.padleft(String.valueOf(a2byte.length), 3, '0');
				baos.write("PI".getBytes());
				baos.write(length.getBytes());
				baos.write(a2byte);
				return ISOUtil.byte2hex(baos.toByteArray());
			} catch (Exception e) {
				throw e;
			} finally {
				baos.close();
				baos = null;
			}
		} else {
			return ISOUtil.byte2hex(fieldPiInter.map2byte(param));
		}
	}

	/**
	 * 上送给开店宝的48域信息<br/>
	 * 注意事项<br/>
	 * 1.应用与扫码消费和扫码查询的时候<br/>
	 * 2.用于指定支付类型(微信/支付宝等)、订单号等信息<br/>
	 * 3.其它交易不会涉及该域<br/>
	 * 其中的信息有:<br/>
	 * C1-交易渠道(C801000-支付宝支付,C802000-微信支付,C80300-银联二维码支付)<br/>
	 * C2-客户端请求流水号<br/>
	 * C3-支付授权码<br/>
	 * C4-商户订单标题<br/>
	 *
	 * @param value
	 *            十六进制格式的48域信息
	 * @return
	 * @throws Exception
	 */
	public String parseField48(String value) throws Exception {
		return field48Inter.dump(value);
	}

	/**
	 * 将字符串中的扫码交易信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 其中的信息有:<br/>
	 * C1-交易渠道(C801000-支付宝支付,C802000-微信支付,C80300-银联二维码支付)<br/>
	 * C2-客户端请求流水号<br/>
	 * C3-支付授权码<br/>
	 * C4-商户订单标题<br/>
	 *
	 * @param value
	 *            十六进制格式的48域信息
	 * @return
	 * @throws Exception
	 */
	public Map<String, String> mapFromF48(String value) throws Exception {
		return field48Inter.str2map(value);
	}

	/**
	 * 构造上送给开店宝的48域信息<br/>
	 * 必须要按照C1，C2，C3的顺序来<br/>
	 * C1-交易渠道(C801000-支付宝支付,C802000-微信支付,C80300-银联二维码支付)<br/>
	 * C2-客户端请求流水号<br/>
	 * C3-支付授权码<br/>
	 * C4-商户订单标题<br/>
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 */
	public String buildField48(Map<String, String> param) throws Exception {
		return ISOUtil.byte2hex(field48Inter.map2byte(param));
	}

	/**
	 * 上送给开店宝的62域信息，一般用于存放交易地址信息。<br/>
	 * 注意事项<br/>
	 * 1、签到的时候，无需上送定位信息；但是需要上其它信息(例如:终端进件标识、银联分期交易开关)<br/>
	 * 2、刷卡消费、扫码消费和电子签名的时候，需要上送该域信息。但是只需要上送定位信息。<br/>
	 *
	 * @param value
	 *            十六进制格式的信息
	 * @return
	 * @throws Exception
	 */
	public String parseField62(String value) throws Exception {
		return field62Inter.dump(value);
	}

	/**
	 * 将字符串中的终端信息转成Map格式，以便获取其中特定的属性。<br/>
	 * 包含的子域信息有:<br/>
	 * FF02-POS基站信息<br/>
	 * FF03-POS交易IP和端口<br/>
	 * FF04-押金交易活动编号ID<br/>
	 * FF05-人脸识别交易卡号<br/>
	 * FF06-产商编号<br/>
	 * FF07-终端型号<br/>
	 * FF08-IMEI<br/>
	 * FF09-IMSI上网卡卡码<br/>
	 * FF10-项目组名称<br/>
	 * FF11-软件版本<br/>
	 * FF12-固件版本<br/>
	 * FF13-参数版本<br/>
	 * FF14-POS基站信息二<br/>
	 * FF15-POS基站信息三<br/>
	 * FF16-终端进件标识<br/>
	 * FF17-进件状态枚举<br/>
	 * FF18-任务编号<br/>
	 * FF19-APP下载地址和提示(用&&拼接)<br/>
	 * FF20-刷脸提额地址和提示(用&&拼接)<br/>
	 * FF21-理财POS协议号<br/>
	 * FF22-银联分期交易开关<br/>
	 *
	 * @param value
	 *            十六进制格式的信息
	 * @return
	 * @throws Exception
	 */
	public Map<String, String> mapFromF62(String value) throws Exception {
		return field62Inter.str2map(value);
	}

	/**
	 * 构造上送给开店宝的62域信息<br/>
	 * <br/>
	 * 签到的时候，需要构造的信息为:<br/>
	 * [FF16] [01][终端进件标识]<br/>
	 * [FF22] [01][银联分期交易开关]<br/>
	 * <br/>
	 * 刷卡消费、扫码消费和电子签名的时候，需要构造的信息为:<br/>
	 * [FF02] [460|08|9509|223627847][POS基站信息]<br/>
	 *
	 * @param key
	 * @param value
	 * @return
	 * @throws Exception
	 */
	public String buildField62(Map<String, String> param) throws Exception {
		return ISOUtil.byte2hex(field62Inter.map2byte(param));
	}

	/**
	 * 测试方法
	 *
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
//		KaiDianBaoHandler handler = new KaiDianBaoHandler();
//		String field46 = "50493034343038303856302E302E352E303034303230323035313630303030333230325732363235393530303030303035";
//		field46 = "3038303856302E302E352E303034303230323035313630303030333230325732363235393530303030303035";
//		System.out.println(handler.parseField46(field46));
//		System.out.println(handler.mapFromF46(field46));
//		System.out.println(handler.buildField46(handler.mapFromF46(field46), true));
//
//		String field48 = "C10743383032303030C20C323430393132303031323131";
//		System.out.println(handler.parseField48(field48));
//		System.out.println(handler.mapFromF48(field48));
//		System.out.println(handler.buildField48(handler.mapFromF48(field48)));
//
//		String field62 = "FF02213436307C30387C393530397C323233363237383437";
//		System.out.println(handler.parseField62(field62));
//		System.out.println(handler.mapFromF62(field62));
//		System.out.println(handler.buildField62(handler.mapFromF62(field62)));
	}
}
