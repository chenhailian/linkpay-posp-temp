package com.linkpay.context;

/**
 * 应用运行时上下文（进程级全局状态）。
 *
 * <p>
 * 承载跨请求共享的进程级配置：模块名（moduleName）与终端上送的应用程序版本（appVersion）。
 * 原由旧的工具类静态字段承载，现已收敛到本类，语义更清晰：
 * 与单笔交易的 {@link TxnContext} 不同，这里的状态是进程级、跨请求共享的。
 * </p>
 *
 * <p>
 * 状态由 {@code AppListener} 在解析报文第 51 域时写入，
 * 由 {@code ParamService} 按模块名查询参数时读取。
 * </p>
 *
 * @project linkpay-posp
 * @author CHAN
 */
public final class AppRuntime {

	private static volatile String moduleName;

	private static volatile String appVersion;

	private AppRuntime() {
	}

	/** 设置模块名 */
	public static void setModuleName(String moduleName) {
		AppRuntime.moduleName = moduleName;
	}

	/** 获取模块名 */
	public static String getModuleName() {
		return moduleName;
	}

	/** 设置应用程序版本 */
	public static void setAppVersion(String appVersion) {
		AppRuntime.appVersion = appVersion;
	}

	/** 获取应用程序版本 */
	public static String getAppVersion() {
		return appVersion;
	}
}
