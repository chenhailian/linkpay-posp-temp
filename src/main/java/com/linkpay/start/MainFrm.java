package com.linkpay.start;

import org.jpos.q2.Q2;

/**
 * 启动类<br/>
 * 生产环境可以无需存在，而直接使用Q2启动
 *
 * @see Q2#main(String[])
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午5:33:55
 */
public class MainFrm {

	/**
	 * 启动方法
	 *
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
		Q2.main(args);
	}

}
