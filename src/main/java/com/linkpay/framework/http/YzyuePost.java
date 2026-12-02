package com.linkpay.framework.http;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.StatusLine;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.config.RequestConfig.Builder;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import com.linkpay.framework.util.Base64;
import com.linkpay.framework.util.StrUtil;

import com.alibaba.fastjson2.JSONObject;

/**
 * @项目: framework
 * @说明: Http/Https通讯的工具类<br/>
 * @作者: CHAN
 * @时间: 2020-6-20 下午2:48:13
 */
public class YzyuePost {

	/**
	 * 通讯配置对象
	 */
	private static RequestConfig config = null;
	/**
	 * 连接对象
	 */
	private static CloseableHttpClient client = null;
	/**
	 * 日志记录对象
	 */
	private static Log logger = LogFactory.getLog(YzyuePost.class);
	/**
	 * 通讯超时时间
	 */
	private static final int TIME_OUT_CONNECT = 25000;
	private static final int TIME_OUT_SOCKET = 40000;
	/**
	 * 异步发送专用超时时间
	 */
	private static final int ASYNC_TIME_OUT_CONNECT = 5000;  // 5秒连接超时
	private static final int ASYNC_TIME_OUT_SOCKET = 5000;   // 5秒接收超时
	/**
	 * 异步发送线程池
	 */
	private static ExecutorService asyncExecutor = null;

	static {
		try {
			RegistryBuilder<ConnectionSocketFactory> builder = RegistryBuilder.create();
			/** 构建HTTP传输协议 **/
			ConnectionSocketFactory plain = PlainConnectionSocketFactory.getSocketFactory();
			builder.register("http", plain);

			/** 构建HTTPS传输协议，排除TLSv1.0/TLSv1.1等不安全协议 **/
			System.setProperty("https.protocols", "TLSv1.3,TLSv1.2");
			SSLContext sslContext = SSLContext.getInstance("TLS");
			sslContext.init(null, new TrustManager[] { new X509Manager() }, new SecureRandom());

			SSLConnectionSocketFactory ssl = new SSLConnectionSocketFactory(
					sslContext,
					new String[] { "TLSv1.3", "TLSv1.2" },
					null,
					new X509Verifier());
			builder.register("https", ssl);
			Registry<ConnectionSocketFactory> registry = builder.build();

			PoolingHttpClientConnectionManager manager = new PoolingHttpClientConnectionManager(registry);
			manager.setMaxTotal(200);// 客户端总并行链接最大数
			manager.setDefaultMaxPerRoute(200);// 每个主机的最大并行链接数
			// 连接池在空闲超过此时间后，使用前先校验连接是否仍有效，防止服务端已关闭连接导致 Connection reset
			manager.setValidateAfterInactivity(5000);

			// 启动空闲连接驱逐线程，定期清理已过期的连接
			Thread idleEvictor = new Thread(() -> {
				try {
					while (!Thread.currentThread().isInterrupted()) {
						Thread.sleep(30000);
						manager.closeExpiredConnections();
						manager.closeIdleConnections(60, TimeUnit.SECONDS);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}, "HttpClient-IdleEvictor");
			idleEvictor.setDaemon(true);
			idleEvictor.start();

			HttpClientBuilder clientBuilder = HttpClients.custom();
			clientBuilder.setConnectionManager(manager);
			clientBuilder.disableAutomaticRetries();// 禁止超时重发
			// 允许重试1次，解决因连接池中 stale 连接导致的 Connection reset 等瞬时故障
			clientBuilder.setRetryHandler(new DefaultHttpRequestRetryHandler(1, true));
			client = clientBuilder.build();

			Builder configBuilder = RequestConfig.custom();
			configBuilder.setSocketTimeout(TIME_OUT_SOCKET);// 设置超时时间
			configBuilder.setConnectTimeout(TIME_OUT_CONNECT);// 设置超时时间
			config = configBuilder.build();

			// 初始化异步发送线程池
			initAsyncExecutor();
		} catch (Exception e) {
			logger.error("创建HTTP/HTTPS连接池失败", e);
		}
	}

	/**
	 * 初始化异步发送线程池
	 */
	private static void initAsyncExecutor() {
		// 自定义线程工厂，为线程设置有意义的名称
		ThreadFactory threadFactory = new ThreadFactory() {
			private final AtomicInteger threadNumber = new AtomicInteger(1);

			@Override
			public Thread newThread(Runnable r) {
				Thread thread = new Thread(r, "AsyncSend-Worker-" + threadNumber.getAndIncrement());
				// 设置为守护线程，防止阻止JVM关闭
				thread.setDaemon(true);
				// 设置优先级
				thread.setPriority(Thread.NORM_PRIORITY);
				return thread;
			}
		};

		// 创建线程池：核心线程2个，最大线程10个，空闲60秒回收，队列容量100
		asyncExecutor = new ThreadPoolExecutor(
			2,                              // 核心线程数
			10,                             // 最大线程数
			60L,                            // 空闲线程存活时间
			TimeUnit.SECONDS,               // 时间单位
			new LinkedBlockingQueue<Runnable>(30),  // 任务队列
			threadFactory,                  // 线程工厂
			new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略：调用者线程执行
		);

		logger.info("异步发送线程池初始化完成 [核心线程数:2, 最大线程数:10, 队列容量:60]");

		// 添加JVM关闭钩子，优雅关闭线程池
		Runtime.getRuntime().addShutdownHook(new Thread() {
			@Override
			public void run() {
				shutdownAsyncExecutor();
			}
		});
	}

	/**
	 * 优雅关闭异步发送线程池
	 */
	private static void shutdownAsyncExecutor() {
		if (asyncExecutor != null && !asyncExecutor.isShutdown()) {
			logger.info("开始关闭异步发送线程池...");
			asyncExecutor.shutdown();
			try {
				// 等待60秒让正在执行的任务完成
				if (!asyncExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
					logger.warn("线程池未能在60秒内完成所有任务，强制关闭");
					asyncExecutor.shutdownNow();
					// 再等待30秒
					if (!asyncExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
						logger.error("线程池强制关闭失败");
					}
				}
				logger.info("异步发送线程池已关闭");
			} catch (InterruptedException e) {
				logger.error("等待线程池关闭时被中断", e);
				asyncExecutor.shutdownNow();
				Thread.currentThread().interrupt();
			}
		}
	}

	/**
	 * 通讯的测试方法
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
		Log logger = LogFactory.getLog(YzyuePost.class);
		String url = "https://www.shuhaige.net/102325/";
		YzyuePost.receiveBySend(logger, url, null, StandardCharsets.UTF_8);
	}

	/**
	 * 以POST的方式发送报文信息
	 *
	 * @param logger
	 *            日志对象
	 * @param url
	 *            发送地址
	 * @param head
	 *            报文头信息
	 * @param body
	 *            报文体信息
	 * @param charset
	 *            通讯编码
	 * @return
	 * @throws Exception
	 */
	public static String receiveBySend(Log logger, String url, Map<String, String> head, Map<String, String> body, Charset charset) throws Exception {
		HttpPost post = null;
		CloseableHttpResponse response = null;
		try {
			logger.info("ServerAddress:" + url);
			post = new HttpPost(url);
			dumpRequestBody(logger, post, body, charset);
			post.setConfig(config);
			dumpRequestHead(logger, post, head);
			response = client.execute(post);
			validateResponse(logger, post, response);
			// dumpResponseHead(logger, response);
			byte[] b = dumpResponseBody(logger, post, response);
			String result = new String(b, charset);
			logger.info("响应报文体:\r\n" + result);
			return result;
		} catch (UnknownHostException e) {
			post.abort();
			throw new Exception("找不到主机[" + e.getMessage() + "]");
		} catch (ConnectTimeoutException e) {
			post.abort();
			logger.error("连接超时[连接超时:" + TIME_OUT_CONNECT + "ms]", e);
			throw new Exception("连接超时,请稍后重试");
		} catch (SocketTimeoutException e) {
			post.abort();
			logger.error("读取超时[读取超时:" + TIME_OUT_SOCKET + "ms]", e);
			throw new Exception("读取超时,请稍后重试");
		} catch (NullPointerException e) {
			post.abort();
			logger.error("发送失败", e);
			throw new Exception("系统异常");
		} catch (Exception e) {
			post.abort();
			logger.error("发送失败", e);
			throw new Exception("发送失败:" + e.getMessage());
		} finally {
			if (response != null) {
				response.close();
			}
			if (post != null) {
				post.releaseConnection();
			}
		}
	}

	/**
	 * 以POST的方式发送报文信息
	 *
	 * @param logger
	 *            日志对象
	 * @param url
	 *            发送地址
	 * @param head
	 *            报文头信息
	 * @param body
	 *            报文体信息
	 * @param charset
	 *            通讯编码
	 * @return
	 * @throws Exception
	 */
	public static String receiveBySend(Log logger, String url, Map<String, String> head, String body, Charset charset) throws Exception {
		HttpPost post = null;
		CloseableHttpResponse response = null;
		try {
			logger.info("Server URL:" + url);
			post = new HttpPost(url);
			dumpRequestBody(logger, post, body, charset);
			post.setConfig(config);
			dumpRequestHead(logger, post, head);
			response = client.execute(post);
			validateResponse(logger, post, response);
//			dumpResponseHead(logger, response);
			byte[] b = dumpResponseBody(logger, post, response);
			String result = new String(b, charset);
			logger.info("Response Body:\r\n" + result);
			return result;
		} catch (UnknownHostException e) {
			post.abort();
			throw new Exception("No Host[" + e.getMessage() + "]");
		} catch (ConnectTimeoutException e) {
			post.abort();
			logger.error("Connect Timeout:" + TIME_OUT_CONNECT + "ms", e);
			throw new Exception("Connect Timeout, Please Try Again.");
		} catch (SocketTimeoutException e) {
			post.abort();
			logger.error("Read Timeout:" + TIME_OUT_SOCKET + "ms", e);
			throw new Exception("Read Timeout, Please Try Again.");
		} catch (NullPointerException e) {
			post.abort();
			logger.error("Send Error", e);
			throw new Exception("System Error");
		} catch (Exception e) {
			post.abort();
			logger.error("Send Error", e);
			throw new Exception("Send Error:" + e.getMessage());
		} finally {
			if (response != null) {
				response.close();
			}
			if (post != null) {
				post.releaseConnection();
			}
		}
	}

	/**
	 * 以GET的方式发送报文信息
	 *
	 * @param logger
	 *            日志对象
	 * @param url
	 *            发送地址
	 * @param head
	 *            报文头信息
	 * @param charset
	 *            通讯编码
	 * @return
	 * @throws Exception
	 */
	public static String receiveBySend(Log logger, String url, Map<String, String> head, Charset charset) throws Exception {
		HttpGet get = null;
		CloseableHttpResponse response = null;
		try {
			logger.info("ServerHost:" + url);
			get = new HttpGet(url);
			get.setConfig(config);
			dumpRequestHead(logger, get, head);
			response = client.execute(get);
			validateResponse(logger, get, response);
			dumpResponseHead(logger, response);
			byte[] b = dumpResponseBody(logger, get, response);
			String result = new String(b, charset);
			logger.info("Response Body:\r\n" + result);
			return result;
		} catch (UnknownHostException e) {
			get.abort();
			throw new Exception("No Host[" + e.getMessage() + "]");
		} catch (ConnectTimeoutException e) {
			get.abort();
			logger.error("Connect Timeout:" + TIME_OUT_CONNECT + "ms", e);
			throw new Exception("Connect Timeout, Pls Try Again.");
		} catch (SocketTimeoutException e) {
			get.abort();
			logger.error("Read Timeout:" + TIME_OUT_SOCKET + "ms", e);
			throw new Exception("Read Timeout, Pls Try Again.");
		} catch (NullPointerException e) {
			get.abort();
			logger.error("Send Error", e);
			throw new Exception("System Exception");
		} catch (Exception e) {
			if (get != null) {
				get.abort();
			}
			logger.error("Send Error", e);
			throw new Exception("Send Error:" + e.getMessage());
		} finally {
			if (response != null) {
				response.close();
			}
			if (get != null) {
				get.releaseConnection();
			}
		}
	}

	/**
	 * 发送的报文头数据
	 *
	 * @param logger
	 *            日志对象
	 * @param http
	 *            POST请求对象
	 * @param head
	 *            请求的报文头
	 */
	private static void dumpRequestHead(Log logger, HttpRequestBase http, Map<String, String> head) {
		if (head == null || head.size() == 0) {
			return;
		}
		StringBuffer sb = new StringBuffer();
		sb.append("Request Head:");
		Set<String> set = head.keySet();
		Iterator<String> it = set.iterator();
		while (it.hasNext()) {
			String key = it.next();
			String value = head.get(key);
			http.addHeader(key, value);
			sb.append("\r\n[" + key + "] --> [" + value + "]");
		}
		logger.info(sb.toString());
	}

	/**
	 * 打印请求的报文体
	 *
	 * @param logger
	 *            日志对象
	 * @param post
	 *            POST请求对象
	 * @param body
	 *            报文体
	 * @param charset
	 *            通讯编码
	 * @throws UnsupportedEncodingException
	 */
	private static void dumpRequestBody(Log logger, HttpPost post, Map<String, String> body, Charset charset) throws UnsupportedEncodingException {
		if (body == null || body.size() == 0) {
			return;
		}
		StringBuffer sb = new StringBuffer();
		sb.append("设置报文体:");
		List<NameValuePair> nvps = new ArrayList<NameValuePair>();
		Set<String> set = body.keySet();
		Iterator<String> it = set.iterator();
		while (it.hasNext()) {
			String key = it.next();
			String value = body.get(key);
			nvps.add(new BasicNameValuePair(key, value));
			sb.append("\r\n[" + key + "] --> [" + value + "]");
		}
		post.setEntity(new UrlEncodedFormEntity(nvps, charset));
		logger.info(sb.toString());
	}

	/**
	 * 打印请求的报文体
	 *
	 * @param logger
	 *            日志对象
	 * @param post
	 *            POST请求对象
	 * @param body
	 *            报文体
	 * @param charset
	 *            通讯编码
	 * @throws UnsupportedEncodingException
	 */
	private static void dumpRequestBody(Log logger, HttpPost post, String body, Charset charset) throws UnsupportedEncodingException {
		if (StrUtil.isEmpty(body)) {
			return;
		}
		StringBuffer sb = new StringBuffer();
		sb.append("Request Body:\r\n");
		sb.append(body);
		post.setEntity(new StringEntity(body, charset));
		String result = sb.toString();
		// 完整打印请求体，不再截断
		logger.info(result);

		// 如果内容过长，额外打印长度信息
		if (result.length() > 2000) {
			logger.info("Request Body Length: " + result.length() + " characters");
		}

	}

	/**
	 * 验证响应状态
	 *
	 * @param logger
	 *            日志对象
	 * @param http
	 *            POST请求对象
	 * @param response
	 *            响应对象
	 * @throws Exception
	 */
	private static void validateResponse(Log logger, HttpRequestBase http, CloseableHttpResponse response) throws Exception {
		if (response == null) {
			http.abort();
			throw new Exception("响应失败");
		}
		StatusLine status = response.getStatusLine();
		if (status == null) {
			http.abort();
			throw new Exception("响应状态为空");
		}
		logger.info("HTTP Status[" + status.getStatusCode() + "]," + status.getReasonPhrase());
	}

	/**
	 * 打印响应的报文头
	 *
	 * @param logger
	 *            日志对象
	 * @param response
	 *            响应对象
	 */
	private static JSONObject dumpResponseHead(Log logger, CloseableHttpResponse response) {
		Header[] headerArray = response.getAllHeaders();
		if (headerArray == null || headerArray.length == 0) {
			logger.warn("报文头内容为空");
			return null;
		}
		JSONObject obj = new JSONObject();
		StringBuffer sb = new StringBuffer();
		sb.append("Response Head:");
		for (int i = 0; i < headerArray.length; i++) {
			Header header = headerArray[i];
			sb.append("\r\n[" + header.getName() + "] --> [" + header.getValue() + "]");
			obj.put(header.getName(), header.getValue());
		}
		logger.info(sb.toString());
		return obj;
	}

	/**
	 * 打印响应的报文体
	 *
	 * @param logger
	 *            日志对象
	 * @param http
	 *            POST请求对象
	 * @param response
	 *            响应对象
	 * @return
	 */
	private static byte[] dumpResponseBody(Log logger, HttpRequestBase http, CloseableHttpResponse response) {
		HttpEntity entity = response.getEntity();
		if (entity == null) {
			http.abort();
			logger.warn("报文体内容为空");
			return new byte[]{};
		}
		InputStream is = null;
		try {
			is = entity.getContent();
			byte[] b = EntityUtils.toByteArray(entity);
			EntityUtils.consume(entity);
			return b;
		} catch (Exception e) {
			logger.error("解析响应内容异常", e);
			return new byte[]{};
		} finally {
			try {
				if (is != null) {
					is.close();
				}
			} catch (Exception e) {
			}
		}
	}

	/**
	 * 发送报文信息（支持同步/异步+重试机制）
	 * maxRetries=0：同步阻塞发送，只发一次，不管成功失败都退出
	 * maxRetries=1：异步发送一次，不重试
	 * maxRetries>1：异步发送，失败后重试maxRetries-1次
	 *
	 * @param logger
	 *            日志对象
	 * @param url
	 *            发送地址
	 * @param head
	 *            报文头信息
	 * @param body
	 *            报文体信息
	 * @param charset
	 *            通讯编码
	 * @param maxRetries
	 *            最大发送次数（0=同步阻塞仅发一次，1=异步仅发一次，2=异步失败后重试1次，以此类推）
	 */
	public static void asyncSendWithRetry(final Log logger, final String url, final Map<String, String> head,
			final String body, final Charset charset, final int maxRetries) {

		// maxRetries=0：同步阻塞发送
		if (maxRetries == 0) {
			HttpPost post = null;
			CloseableHttpResponse response = null;
			try {
				logger.info("Sync Send [maxRetries=0] URL:" + url);

				post = new HttpPost(url);
				dumpRequestBody(logger, post, body, charset);
				post.setConfig(config);
				dumpRequestHead(logger, post, head);
				response = client.execute(post);

				StatusLine status = response.getStatusLine();
				int statusCode = status.getStatusCode();
				logger.info("Sync Response Status[" + statusCode + "], " + status.getReasonPhrase());

				if (statusCode == 200) {
					byte[] b = dumpResponseBody(logger, post, response);
					String result = new String(b, charset);
					JSONObject data = JSONObject.parseObject(result);
					int resultCode = data.getInteger("code");
					if (resultCode == 200 || resultCode == 20000) {
						logger.info("Sync Send Success, Response:" + result);
					} else {
						logger.warn("Sync Send Failed with result code: " + resultCode);
					}
				} else {
					logger.warn("Sync Send Failed with status code: " + statusCode);
				}

			} catch (ConnectTimeoutException e) {
				logger.error("Sync Send Connect Timeout", e);
			} catch (SocketTimeoutException e) {
				logger.error("Sync Send Read Timeout", e);
			} catch (Exception e) {
				logger.error("Sync Send Error", e);
			} finally {
				try {
					if (response != null) {
						response.close();
					}
				} catch (Exception e) {
				}
				try {
					if (post != null) {
						post.releaseConnection();
					}
				} catch (Exception e) {
				}
			}
			return;
		}

		// maxRetries>=1：异步发送
		try {
			asyncExecutor.submit(new Runnable() {
				@Override
				public void run() {
					RequestConfig asyncConfig = RequestConfig.custom()
							.setConnectTimeout(ASYNC_TIME_OUT_CONNECT)
							.setSocketTimeout(ASYNC_TIME_OUT_SOCKET)
							.build();

					// 重试间隔序列（秒）：1, 5, 30, 60, 300, 1800, 3600
					final int[] retryIntervals = {1, 5, 30, 60, 300, 1800, 3600};

					int attempt = 0;
					boolean success = false;

					while (attempt < maxRetries && !success) {
						HttpPost post = null;
						CloseableHttpResponse response = null;

						try {
							if (attempt == 0) {
								logger.info("Async Send [Attempt 1/" + maxRetries + "] URL:" + url);
							} else {
								logger.info("Async Send [Retry " + attempt + "/" + (maxRetries - 1) + "] URL:" + url);
							}

							post = new HttpPost(url);
							dumpRequestBody(logger, post, body, charset);
							post.setConfig(asyncConfig);
							dumpRequestHead(logger, post, head);
							response = client.execute(post);

							StatusLine status = response.getStatusLine();
							int statusCode = status.getStatusCode();
							logger.info("Async Response Status[" + statusCode + "], " + status.getReasonPhrase());

							if (statusCode == 200) {
								byte[] b = dumpResponseBody(logger, post, response);
								String result = new String(b, charset);
								JSONObject data = JSONObject.parseObject(result);
								int resultCode = data.getInteger("code");
								if (resultCode == 200 || resultCode == 20000) {
									success = true;
								}
								logger.info("Async Send Response:" + result);
							} else {
								logger.warn("Async Send Failed with status code: " + statusCode);
							}

						} catch (ConnectTimeoutException e) {
							logger.error("Async Send Connect Timeout", e);
						} catch (SocketTimeoutException e) {
							logger.error("Async Send Read Timeout", e);
						} catch (Exception e) {
							logger.error("Async Send Error", e);
						} finally {
							try {
								if (response != null) {
									response.close();
								}
							} catch (Exception e) {
							}
							try {
								if (post != null) {
									post.releaseConnection();
								}
							} catch (Exception e) {
							}
						}

						attempt++;

						// 未成功且还有重试次数，等待后重试
						if (!success && attempt < maxRetries) {
							int intervalIndex = Math.min(attempt - 1, retryIntervals.length - 1);
							int retryInterval = retryIntervals[intervalIndex];
							logger.info("Will retry after " + retryInterval + " seconds...");
							try {
								Thread.sleep(retryInterval * 1000L);
							} catch (InterruptedException ie) {
								logger.error("Sleep interrupted during retry", ie);
								Thread.currentThread().interrupt();
								break;
							}
						}
					}

					if (!success) {
						logger.error("Async Send Failed after " + maxRetries + " attempts");
					}
				}
			});
			logger.info("Async send task submitted to thread pool");
		} catch (Exception e) {
			logger.error("Failed to submit async send task to thread pool", e);
			// 如果线程池提交失败，可以考虑降级为同步发送或记录到队列
		}
	}

	/**
	 * 异步发送HTTP POST请求（仅发送一次，不重试）
	 * 使用线程池异步执行，调用方立即返回，不阻塞
	 *
	 * @param logger
	 *            日志对象
	 * @param url
	 *            发送地址
	 * @param head
	 *            报文头信息
	 * @param body
	 *            报文体信息
	 * @param charset
	 *            通讯编码
	 */
	public static void asyncSendOnce(final Log logger, final String url, final Map<String, String> head,
			final String body, final Charset charset) {
		try {
			asyncExecutor.submit(new Runnable() {
				@Override
				public void run() {
					RequestConfig asyncConfig = RequestConfig.custom()
							.setConnectTimeout(ASYNC_TIME_OUT_CONNECT)
							.setSocketTimeout(ASYNC_TIME_OUT_SOCKET)
							.build();

					HttpPost post = null;
					CloseableHttpResponse response = null;
					try {
						logger.info("Async Send Once URL:" + url);

						post = new HttpPost(url);
						dumpRequestBody(logger, post, body, charset);
						post.setConfig(asyncConfig);
						dumpRequestHead(logger, post, head);
						response = client.execute(post);

						StatusLine status = response.getStatusLine();
						int statusCode = status.getStatusCode();
						logger.info("Async Send Once Response Status[" + statusCode + "], " + status.getReasonPhrase());

						if (statusCode == 200 ) {
							byte[] b = dumpResponseBody(logger, post, response);
							String result = new String(b, charset);
							JSONObject data = JSONObject.parseObject(result);
							int resultCode = data.getInteger("code");
							if(resultCode == 200 || resultCode == 20000){
								logger.info("Async Send Once Success, Response:" + result);
							}
							logger.warn("Async Send Once Failed with result code : " + resultCode);
						} else {
							logger.warn("Async Send Once Failed with status code: " + statusCode);
						}

					} catch (ConnectTimeoutException e) {
						logger.error("Async Send Once Connect Timeout", e);
					} catch (SocketTimeoutException e) {
						logger.error("Async Send Once Read Timeout", e);
					} catch (Exception e) {
						logger.error("Async Send Once Error", e);
					} finally {
						try {
							if (response != null) {
								response.close();
							}
						} catch (Exception e) {
						}
						try {
							if (post != null) {
							post.releaseConnection();
							}
						} catch (Exception e) {
						}
					}
				}
			});
			logger.info("Async send once task submitted to thread pool");
		} catch (Exception e) {
			logger.error("Failed to submit async send once task to thread pool", e);
		}
	}
}
