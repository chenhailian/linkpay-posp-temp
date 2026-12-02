package com.linkpay.logger;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.apache.log4j.helpers.FileWatchdog;
import org.apache.log4j.xml.DOMConfigurator;
import org.jpos.core.Configurable;
import org.jpos.core.Configuration;
import org.jpos.core.ConfigurationException;
import org.jpos.util.LogEvent;
import org.jpos.util.LogListener;

/**
 * <b>日志的工具类<b>
 * <p>
 * <li>
 * 用于在JPOS中对Log4j的进行支持，需要在JPOS的配置文件中进行引用。</li><br/>
 * <li>
 * 与POS收单前置交易系统通用。</li>
 * </p>
 *
 * @author CHAN
 * @date 2015-3-1
 */
public class Log4jListener implements LogListener, Configurable {

	/**
	 * Log4j中的级别
	 */
	private Level level;
	/**
	 * Log4j中所对应的logger对象
	 */
	private String logName;

	/**
	 * 构造方法
	 */
	public Log4jListener() {
		setLevel(Level.DEBUG_INT);
	}

	/**
	 * 设置Log4j的logger对象
	 *
	 * @param logName
	 */
	public void setLogName(String logName) {
		this.logName = logName;
	}

	/**
	 * 设置LOg4j的级别
	 *
	 * @param level
	 */
	public void setLevel(int level) {
		this.level = Level.toLevel(level);
	}

	/**
	 * 设置LOg4j的级别
	 *
	 * @param level
	 */
	public void setLevel(String level) {
		this.level = Level.toLevel(level);
	}

	public void close() {
	}

	/**
	 * 获取配置信息
	 */
	@Override
	public void setConfiguration(Configuration cfg)
			throws ConfigurationException {
		String config = cfg.get("config");
		long watch = cfg.getLong("watch");
		this.logName = cfg.get("log-name");
		if (watch == 0) {
			watch = FileWatchdog.DEFAULT_DELAY;
		}

		// 打印工作目录信息用于诊断
		System.out.println("[Log4jListener] Current working directory: " + System.getProperty("user.dir"));
		System.out.flush();
		System.out.println("[Log4jListener] Config path: " + config);
		System.out.flush();
		System.out.println("[Log4jListener] Log name: " + logName);
		System.out.flush();

		if (config != null && !config.trim().equals("")) {
			// 检查文件是否存在
			java.io.File configFile = new java.io.File(config);
			System.out.println("[Log4jListener] Checking config file: " + configFile.getAbsolutePath());
			System.out.flush();
			System.out.println("[Log4jListener] Config file exists: " + configFile.exists());
			System.out.flush();

			if (configFile.exists()) {
				System.out.println("[Log4jListener] Config file type: " + (config.endsWith(".xml") ? "XML" : "Properties"));
				System.out.flush();

				try {
					if (config.endsWith(".properties")) {
						// 使用 PropertyConfigurator 加载 .properties 文件
						System.out.println("[Log4jListener] Using PropertyConfigurator.configureAndWatch...");
						System.out.flush();
						PropertyConfigurator.configureAndWatch(config, watch);
					} else {
						// 使用 DOMConfigurator 加载 .xml 文件
						System.out.println("[Log4jListener] Using DOMConfigurator.configureAndWatch...");
						System.out.flush();
						DOMConfigurator.configureAndWatch(config, watch);
					}

					System.out.println("[Log4jListener] Configuration completed");
					System.out.flush();
					System.out.println("[Log4jListener] Log4j configured successfully with: " + configFile.getAbsolutePath());
					System.out.flush();

					// 验证logger是否正确初始化
					Logger testLogger = Logger.getLogger("q2Log");
					System.out.println("[Log4jListener] Logger 'q2Log' effective level: " + testLogger.getEffectiveLevel());
					System.out.flush();
					System.out.println("[Log4jListener] Logger 'q2Log' has appenders: " + testLogger.getAllAppenders().hasMoreElements());
					System.out.flush();
				} catch (Exception e) {
					System.err.println("[Log4jListener] ERROR: Exception while configuring log4j:");
					System.err.flush();
					e.printStackTrace();
					System.err.flush();
				}
			} else {
				System.err.println("[Log4jListener] ERROR: Log4j config file not found: " + configFile.getAbsolutePath());
			}
		}
		setLevel(cfg.get("priority"));
		System.out.println("[Log4jListener] Log level set to: " + cfg.get("priority"));
		System.out.flush();
		System.out.println("[Log4jListener] ============== Configuration Complete ==============");
		System.out.flush();
	}

	/**
	 * 记录日志信息
	 */
	@Override
	public synchronized LogEvent log(LogEvent ev) {
		Logger logger = Logger.getLogger(this.logName);
		if (logger.isEnabledFor(level)) {
			ByteArrayOutputStream baos = null;
			try {
				baos = new ByteArrayOutputStream();
				PrintStream p = new PrintStream(baos);
				ev.dump(p, "");
				logger.log(level, baos.toString());
			} finally {
				try {
					if (baos != null) {
						baos.close();
					}
				} catch (IOException e) {
				}
			}
		}
		return ev;
	}
}
