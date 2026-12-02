package com.linkpay.framework.file;

/**
 *
 * @项目: framework
 * @说明: 动态的配置接口<br/>
 * @作者: CHAN
 * @时间: 2022-7-25 下午3:53:06
 */
public interface DynamicConfig {

	/**
	 * 重新加载配置信息
	 *
	 * @throws Exception
	 */
	public boolean reload() throws Exception;

}
