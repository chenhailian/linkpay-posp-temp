package com.linkpay.framework.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * @项目: framework
 * @说明: 验证的工具类<br/>
 * @作者: CHAN
 * @时间: 2020-11-3 下午4:47:26
 */
public class ValidUtil {

	/**
	 * 获取今年的年份
	 */
	private static int YEAR = Calendar.getInstance().get(Calendar.YEAR);

	private static List<String> CERT_PREFIX_2 = new ArrayList<String>();

	private static Map<String, Integer[]> PUBLIC_ACCOUNT = new HashMap<String, Integer[]>();

	static {
		/** 1开头代表华北地区 **/
		CERT_PREFIX_2.add("11");
		CERT_PREFIX_2.add("12");
		CERT_PREFIX_2.add("13");
		CERT_PREFIX_2.add("14");
		CERT_PREFIX_2.add("15");
		/** 2开头代表东北地区 **/
		CERT_PREFIX_2.add("21");
		CERT_PREFIX_2.add("22");
		CERT_PREFIX_2.add("23");
		/** 3开头代表华东地区 **/
		CERT_PREFIX_2.add("31");
		CERT_PREFIX_2.add("32");
		CERT_PREFIX_2.add("33");
		CERT_PREFIX_2.add("34");
		CERT_PREFIX_2.add("35");
		CERT_PREFIX_2.add("36");
		CERT_PREFIX_2.add("37");
		/** 4开头代表华中、华南地区 **/
		CERT_PREFIX_2.add("41");
		CERT_PREFIX_2.add("42");
		CERT_PREFIX_2.add("43");
		CERT_PREFIX_2.add("44");
		CERT_PREFIX_2.add("45");
		CERT_PREFIX_2.add("46");
		/** 5开头代表西南地区 **/
		CERT_PREFIX_2.add("50");
		CERT_PREFIX_2.add("51");
		CERT_PREFIX_2.add("52");
		CERT_PREFIX_2.add("53");
		CERT_PREFIX_2.add("54");
		/** 6开头代表西北地区 **/
		CERT_PREFIX_2.add("61");
		CERT_PREFIX_2.add("62");
		CERT_PREFIX_2.add("63");
		CERT_PREFIX_2.add("64");
		CERT_PREFIX_2.add("65");
		/** 7,8开头代表台湾，香港，澳门地区 **/
		CERT_PREFIX_2.add("71");
		CERT_PREFIX_2.add("81");
		CERT_PREFIX_2.add("82");

		PUBLIC_ACCOUNT.put("102", new Integer[] { 19 });// 工商银行(地区代码4位(13为安徽)+网点号4位+账户性质应用号2位(09基本户，19一般户，29专户，39临时户)+账号顺序号7位+校验码2位)
		PUBLIC_ACCOUNT.put("103", new Integer[] { 17 });// 农业银行(行别代码2位(安徽12开头)+交换号4位+辖带号1位+账号顺序号9位+校验码1位)
		PUBLIC_ACCOUNT.put("104", new Integer[] { 12 });// 中国银行
		PUBLIC_ACCOUNT.put("105", new Integer[] { 20 });// 建设银行(地区代码3位(安徽34开头)+币种代码2位+交换号及辖带号6位+账号类别2位+账号顺序号6位+校验码1位)

		PUBLIC_ACCOUNT.put("201", new Integer[] { 20 });// 国家开发银行(机构代码4位+币种代码3位+序列号7位+检验号2位+预留位4位)
		PUBLIC_ACCOUNT.put("202", new Integer[] { 12 });// 进出口银行(科目号6位+顺序号5位+校验号1位)
		PUBLIC_ACCOUNT.put("203", new Integer[] { 20 });// 农发银行(地区代码4位+行别代码2位+交换号4位+帐号顺序号8位+校验号2位+存款属性1位)

		PUBLIC_ACCOUNT.put("301", new Integer[] { 21 });// 交通银行(地区代码3位(合肥341)+开户识别码6位+账户标志码2位+账号顺序号8位+效验码2位)
		PUBLIC_ACCOUNT.put("310", new Integer[] { 20 });// 浦发银行(开户位置标识(6位，开户机构号为1-4位，如合肥：58XX)+账户类型代码3位+币种2位+校验码1位+顺序号8位)
		PUBLIC_ACCOUNT.put("302", new Integer[] { 19 });// 中信银行(‘8’+法人编号(1)+开户分行号(3)+币种(2)+业务种类(2)+校验位(2)+序号(8))

		PUBLIC_ACCOUNT.put("303", new Integer[] { 17 });// 光大银行(机构号(4，如7669合肥分行)+货币币种(2，如01人民币、12英镑、13港币、14美元、28加币、29澳元、38欧元、)+账户类型(2，如88活期、81定期、83贷款账户)+7位顺序号+2号效验位)
		PUBLIC_ACCOUNT.put("304", new Integer[] { 17 });// 华夏银行(1+机构代码(2，合肥47)+机构当地网点顺序号(2位)+账号顺序号11位+校验码1位)
		PUBLIC_ACCOUNT.put("305", new Integer[] { 16, 9 });// 民生银行(一级分行代码2位+机构代码2位+币别2位(01人民币)+随机编码10位)
		PUBLIC_ACCOUNT.put("306", new Integer[] { 18, 19 });// 广发银行(955088+(8位客户号)+(3位顺序号)+(2位校验位).)
		PUBLIC_ACCOUNT.put("307", new Integer[] { 14 });// 深发银行(作业码2位(10或者11)+客户编号10位+顺序号2位)
		PUBLIC_ACCOUNT.put("309", new Integer[] { 18 });// 兴业银行(地区号(2，安徽49)+机构代号(3)+货币种类(2，如01人民币、11欧元、12英镑、13港币、14美元等)+业务种类(3，如001活期账户，002定期账户，003贷款账户等)+账号序号(6)+校验码(2))
		PUBLIC_ACCOUNT.put("308", new Integer[] { 15 });// 招商银行(客户号(10，3位客户号前缀+7位顺序号)+货币号(2，该账户的货币种类：如10代表人民币，21代表港币，32代表美元，65代表日元，35代表欧元，29代表澳洲元)+顺序号(3，系统按顺序自动生成))
		PUBLIC_ACCOUNT.put("315", new Integer[] { 18 });// 恒丰银行
		PUBLIC_ACCOUNT.put("316", new Integer[] { 22 });// 浙商银行(地区号4位+机构号5位+币种代码2位+业务种类3位+顺序号6位+校验码2位)
		PUBLIC_ACCOUNT.put("318", new Integer[] { 16 });// 渤海银行(客户号10位(客户号是系统根据客户提供的有效证件号码自动生成的10位数字代码，一个证件号码只能产生一个客户号，且全国通用)+账号顺序号4位+校验码2位)
		PUBLIC_ACCOUNT.put("319", new Integer[] { 18, 19 });// 徽商银行(客户号(10，客户新开户时所生成的编号，该号唯一，2、5开头-对公客户号)+校验位(1)+业务编码(1)+顺序号(6))
		PUBLIC_ACCOUNT.put("325", new Integer[] { 11 });// 上海银行(分类码2位+顺序号8位+校验码1位)

		PUBLIC_ACCOUNT.put("403", new Integer[] { 18 });// 邮储银行((新对公)9+4位区域代码+1位校验位+2位账户种类+10位顺序号，安徽934开头)
		PUBLIC_ACCOUNT.put("410", new Integer[] { 14 });// 平安银行(账户类别(2，如：19—同业账户；11、15—公司客户)+顺序号(10)+校验码(2))

		PUBLIC_ACCOUNT.put("502", new Integer[] { 15 });// 东亚银行(区域码(1，大陆为“1”)+机构号(4，即网点号，如合肥分行4900)+顺序号(6)+校验位(1)+产品号(3，代表存款账户类型，例：100-Saving账户、400-Current账户、300-定期账户、888-显卓理财账户、999-私人银行账户、499-待核查账户等))
		PUBLIC_ACCOUNT.put("503", new Integer[] { 14 });// 南洋银行(银行编码3位(南洋中国043)+分支行代码3位(合肥443)+作业代码1位+账户编号6位+校验码1位)
		PUBLIC_ACCOUNT.put("564", new Integer[] { 17 });// 瑞穗银行(6位地区识别号(行内系统转人行支付系统转换号)+2位币种识别+3位网点号+1位账号性质代码+4位顺序号+1位检验码6位地区代码为361018)

		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{23});//安徽省联社(12位客户号(对私客户1开头，对公/同业客户2或6开头)+中间10位是顺序号(3位的账户类型+7位序号)+1位校验位)
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{19});//杭州银行(地区号5位+账户性质3位+银行代码1位+顺序号9位+校验码1位)
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{15});//东莞银行(5+校验位(1位)+000+机构号(4位)+顺序号(6位))
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{18});//九江银行(地区号(2，合肥地区61)+机构代号(3)+货币种类(2)+业务种类(3)+账号序号(6)+校验位(2))
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{17});//农商银行(交换号6位+辖带号1位+业务代码3位+顺序号5位+校验码2位)
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{17});//宁波银行(网点号4位+币种代码2位+类别2位+顺序号7位+校验码2位)
		// PUBLIC_ACCOUNT.put("", new
		// Integer[]{17});//南京银行(机构号4位+币种代码2位+业务代码4位+顺序号6位+校验码1位)
	}

	/**
	 * 判断是否属于手机号码
	 *
	 * @return
	 */
	public static boolean isMobile(String mobile) {
		if (StrUtil.isEmpty(mobile)) {
			return false;
		}
		Pattern p0 = Pattern.compile("^[1][3-9][0-9]{9}$");
		if (!p0.matcher(mobile).matches()) {
			return false;
		}
		return true;
	}

	/**
	 * 判断是否属于身份证<br/>
	 * 验证以下内容:<br/>
	 * 1.省份代码<br/>
	 * 2.年份(当前100年以内)<br/>
	 * 3.月份<br/>
	 * 4.日期<br/>
	 * 5.校验位<br/>
	 *
	 * @param idcard
	 * @return
	 */
	public static boolean isCertno(String idcard) {
		String regex = "\\d{15}|\\d{17}[\\dxX]";
		if (!idcard.matches(regex)) {
			return false;
		}
		if (idcard.length() == 15) {
			StringBuffer sb = new StringBuffer(idcard);
			sb = sb.insert(6, "19");
			idcard = sb.toString();
		}
		if (idcard.length() != 18) {
			return false;
		}
		String province = idcard.substring(0, 2);
		if (!CERT_PREFIX_2.contains(province)) {
			return false;
		}
		int year = Integer.parseInt(idcard.substring(6, 10));
		if (year < YEAR - 100 || year > YEAR) {
			return false;
		}
		int month = Integer.parseInt(idcard.substring(10, 12));
		if (month > 12) {
			return false;
		}
		int day = Integer.parseInt(idcard.substring(12, 14));
		if (day > 31) {
			return false;
		}
		String verify1 = idcard.substring(17, 18);
		int remain = 0;
		if (idcard.length() == 18) {
			idcard = idcard.substring(0, 17);
		}
		int[] wi = { 7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2, 1 };
		int[] vi = { 1, 0, 'X', 9, 8, 7, 6, 5, 4, 3, 2 };
		int[] ai = new int[18];
		if (idcard.length() == 17) {
			int sum = 0;
			for (int i = 0; i < 17; i++) {
				String k = idcard.substring(i, i + 1);
				ai[i] = Integer.valueOf(k);
			}
			for (int i = 0; i < 17; i++) {
				sum += wi[i] * ai[i];
			}
			remain = sum % 11;
		}
		String verify2 = (remain == 2 ? "X" : String.valueOf(vi[remain]));
		return verify1.equalsIgnoreCase(verify2);
	}

	/**
	 * 判断是否为卡号<br/>
	 * 采用Luhn算法进行验证
	 *
	 * @param cardno
	 * @return
	 */
	public static boolean isPrivateCardno(String cardno) {
		if (StrUtil.isEmpty(cardno)) {
			return false;
		}
		if (!cardno.matches("[0-9]+")) {
			return false;
		}
		int sum = 0;
		boolean alternate = false;
		for (int i = cardno.length() - 1; i >= 0; i--) {
			int digit = Integer.parseInt(cardno.substring(i, i + 1));
			if (alternate) {
				digit *= 2;
				if (digit > 9) {
					digit = digit % 10 + 1;
				}
			}
			sum += digit;
			alternate = !alternate;
		}
		return sum % 10 == 0;
	}

	/**
	 * 判断对公账户的位数
	 *
	 * @param accountno
	 *            对公户
	 * @param bankCode
	 *            3位的行别
	 * @return 验证结果(1:匹配,0:不匹配,-1:无法识别)
	 */
	public static int isPublicAccount(String accountno, String bankCode) {
		if (StrUtil.isEmpty(accountno)) {
			return 0;
		}
		if (!accountno.matches("[0-9]+")) {
			return 0;
		}
		int length = accountno.length();
		if (PUBLIC_ACCOUNT.containsKey(bankCode)) {
			Integer[] array = PUBLIC_ACCOUNT.get(bankCode);
			for (int i : array) {
				if (i == length) {
					return 1;
				}
			}
			return 0;
		} else {
			return -1;
		}
	}

	/**
	 * 验证组织机构信用代码的校验值<br/>
	 * 2016-07-01后，改为18位编码<br/>
	 * 字符内容：<br/>
	 * 由18位的数字和⼤写字母（不使⽤I、O、Z、S、V）组成<br/>
	 * 编码规则:<br/>
	 * 登记管理部门代码(1位)+机构类别代码(1位)+登记管理机关⾏政区划码(6位)+主体标识码（即组织机构代码，9位）+校验码(1位)<br/>
	 * 校验规则：GB 32100-2015 《法⼈和其他组织统⼀社会信⽤代码编码规则》<br/>
	 *
	 * @param bizno
	 *            组织机构信用代码
	 */
	public static boolean isBizno(String bizno) {
		if (bizno.length() != 18) {
			return false;
		}
		String regex = "^([159Y]{1})([1239]{1})([0-9ABCDEFGHJKLMNPQRTUWXY]{6})([0-9ABCDEFGHJKLMNPQRTUWXY]{9})([0-90-9ABCDEFGHJKLMNP QRTUWXY])$";
		if (!bizno.matches(regex)) {
			return false;
		}
		int[] w = { 1, 3, 9, 27, 19, 26, 16, 17, 20, 29, 25, 13, 8, 24, 10, 30, 28 };
		int sum = 0;
		for (int i = 0; i < w.length; i++) {
			sum += w[i] * checkBizno(bizno.charAt(i));
		}
		int index = 31 - (sum % 31);
		if (index == 31) {
			index = 0;
		}
		return checkBizno(bizno.charAt(17)) == index;
	}

	/**
	 * 将字符 转换为 数字
	 *
	 * @return 返回十进制的数
	 */
	private static int checkBizno(char c) {
		int a = c;
		/** 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' -> c - 55; **/
		if (a >= 65 && a <= 72) {
			return a - 55;
		}
		/** 'J', 'K', 'L', 'M', 'N' -> c - 56; **/
		if (a >= 74 && a <= 78) {
			return a - 56;
		}
		/** 'P', 'Q', 'R' -> c - 57; **/
		if (a >= 80 && a <= 82) {
			return a - 57;
		}
		/** 'T', 'U' -> c - 58; **/
		if (a >= 84 && a <= 85) {
			return a - 58;
		}
		/** 'W', 'X', 'Y' -> c - 59; **/
		if (a >= 87 && a <= 89) {
			return a - 59;
		}
		/** 'I', 'O', 'S', 'V', 'Z' **/
		if (a == 73 || a == 79 || a == 83 || a == 86 || a == 90) {
			throw new RuntimeException("无法将[" + c + "]转成数字");
		}
		return a - 48;
	}

	/**
	 *
	 * 模10、11双模算法的私有方法
	 *
	 * @see #getSn(int, int, List)
	 * @param length
	 * @param n
	 * @param data
	 * @return
	 */
	private static int getPn(int length, int n, List<String> data) {
		if (n == 1) {
			return 10;
		} else {
			int num = getSn(length, n - 1, data);
			if (num % 10 == 0) {
				return 20;
			} else {
				return num % 10 * 2;
			}
		}
	}

	/**
	 * 模10、11双模算法的私有方法
	 *
	 * @see #isBankno(String)
	 * @see #getPn(int, int, List)
	 * @param length
	 * @param n
	 * @param data
	 * @return
	 */
	private static int getSn(int length, int n, List<String> data) {
		return getPn(length, n, data) % 11 + Integer.parseInt(data.get(length - n + 1));
	}

	/**
	 * 判断联行号的校验码是否有误<br/>
	 * 联行号的规则为：<br/>
	 * 行别代码(3位)+地区代码(4位)+分支机构序号(4位)+校验码(1位)<br/>
	 * 校验码算法:模10、11双模算法<br/>
	 *
	 * @param bankno
	 *            12位的联行号
	 * @return
	 */
	public static boolean isBankno(String bankno) {
		if (StrUtil.isEmpty(bankno)) {
			return false;
		}
		if (!bankno.matches("[0-9]+")) {
			return false;
		}

		if (bankno.length() != 12) {
			return false;
		}
		String c = bankno.substring(0, 11) + "x,";
		final int length = 12;
		List<String> data = new ArrayList<String>();
		String[] split = c.split("");
		for (int i = split.length - 1; i >= 0; i--) {
			data.add(split[i]);
		}
		for (int i = 0; i < 10; i++) {
			data.set(1, String.valueOf(i));
			if (getSn(length, length, data) % 10 == 1) {
				data.remove(0);
				Collections.reverse(data);
				StringBuffer sb = new StringBuffer();
				for (String string : data) {
					sb.append(string);
				}
				String result = sb.toString();
				return bankno.endsWith(result.substring(11));
			}
		}
		return false;
	}

	/**
	 * 根据Luhn算法生成虚拟的银行卡卡号
	 *
	 * @param cardBin
	 * @param length
	 * @return
	 * @throws Exception
	 */
	public static String generateCardno(String cardBin, int length) throws Exception {
		StringBuffer sb = new StringBuffer();
		sb.append(cardBin);
		for (int i = cardBin.length(); i < length - 1; i++) {
			sb.append("0");
		}
		String result = sb.toString();
		for (int i = 0; i < 10; i++) {
			if (isPrivateCardno(result + i)) {
				return result + i;
			}
		}
		throw new Exception("生成失败[" + cardBin + "/" + length + "]");
	}

	/**
	 * 测试方法
	 *
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
		System.out.println(generateCardno("621486", 16));
		System.out.println(isPrivateCardno("6214860206841005"));// 判断个人银行卡的校验值
		System.out.println(isPublicAccount("44050164863500000433", "105"));// 判断对公户的账号长度
		System.out.println(isBizno("91520103MA6HC29366"));// 验证营业执照的校验值
		System.out.println(isBankno("314245100058"));// 验证联行号的校验值
	}
}
