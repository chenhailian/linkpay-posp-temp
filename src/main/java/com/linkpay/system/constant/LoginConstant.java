package com.linkpay.system.constant;
/**
 * @项目: framework
 * @说明: 登录的常量<br/>
 * @作者: CHAN
 * @时间: 2020-12-25 下午4:52:19
 */
public interface LoginConstant {

	/**
	 * 登录状态
	 * @author CHAN
	 * @date 2020-12-25 下午4:52:52
	 */
	public interface Status{
		/**
		 * 登录成功
		 */
		public static final int SUCCESS = 1;
		/**
		 * 登录失败
		 */
		public static final int FAILURE = 2;
	}

	/**
	 * 登录状态
	 * @author CHAN
	 * @date 2020-12-25 下午4:52:52
	 */
	public interface Type{

		/**
		 * 登录成功
		 */
		public static final int SUCCESS = 0;
		/**
		 * 参数有误
		 */
		public static final int ERROR_PARAM = 10;
		/**
		 * 密码有误
		 */
		public static final int ERROR_PWD = 11;
		/**
		 * 地区有误
		 */
		public static final int ERROR_AREA = 12;
		/**
		 * 状态有误
		 */
		public static final int ERROR_STATUS = 13;
		/**
		 * 验证码有误
		 */
		public static final int ERROR_CODE = 14;
		/**
		 * 账号不存在
		 */
		public static final int NO_EXIST = 20;
		/**
		 * 多个用户信息
		 */
		public static final int MULTIPLE_USER = 21;
		/**
		 * 用户状态未知
		 */
		public static final int UNKNOWN_STATUS = 22;
		/**
		 * 高频登录
		 */
		public static final int HIGH_FREQ = 23;
	}

	/**
	 * 登录检测的规则
	 * @author CHAN
	 * @date 2020-12-25 下午7:13:25
	 */
	public interface Ruler{

		/**
		 * 登录频率检测的时间(单位：分钟)
		 */
		public static final int FREQ_TIME_INTERVAL = 1;
		/**
		 * 登录频率的最大次数
		 */
		public static final int FREQ_TIME_COUNT = 10;
		/**
		 * 锁定账户的密码错误次数
		 */
		public static final int PWD_ERROR_COUNT = 5;

	}
}
