package com.linkpay.system.constant;
/**
 * @项目: framework
 * @说明: 角色的的常量<br/>
 * @作者: CHAN
 * @时间: 2021-11-28 下午9:23:33
 */
public interface RolerConstant {

	/**
	 * 角色级别
	 * @author CHAN
	 * @date 2021-11-28 下午9:23:33
	 */
	public interface Level{

		/**
		 * 1-超级管理角色<br/>
		 * 能查看所有的角色，用户和日志信息<br/>
		 */
		public static final int SUPER = 1;
		/**
		 * 2-管理角色<br/>
		 * 能查看除了超级管理角色以外的所有角色，用户和日志信息<br/>
		 */
		public static final int MANAGER = 2;
		/**
		 * 3-普通角色<br/>
		 * 只能查看自己的角色，用户和日志信息<br/>
		 */
		public static final int COMMON = 3;
	}
}
