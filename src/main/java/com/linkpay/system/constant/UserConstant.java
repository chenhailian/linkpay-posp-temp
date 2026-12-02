package com.linkpay.system.constant;
/**
 * @项目: framework
 * @说明: 用户的常量信息<br/>
 * @作者: CHAN
 * @时间: 2020-12-25 下午5:03:09
 */
public interface UserConstant {

	/**
	 * 用户状态
	 * @author CHAN
	 * @date 2020-12-25 下午5:04:15
	 */
	public interface Status{
		/**
		 * 正常
		 */
		public static final int COMMON = 1;
		/**
		 * 已锁定
		 */
		public static final int FROZEN = 2;
		/**
		 * 已注销
		 */
		public static final int CANCEL = 3;
	}

}
