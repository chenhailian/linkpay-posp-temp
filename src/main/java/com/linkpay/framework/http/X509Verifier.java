package com.linkpay.framework.http;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

/**
 * @项目: framework
 * @说明: Https验证的实现类<br/>
 * @作者: CHAN
 * @时间: 2020-6-20 下午2:45:22
 */
public class X509Verifier implements HostnameVerifier {

	@Override
	public boolean verify(String hostname, SSLSession session) {
		return true;
	}
}
