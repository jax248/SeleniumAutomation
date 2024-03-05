package com.csf.base;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.BasicCookieStore;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;

import com.csf.reporter.Log;

/**
 * This class keeps the state of the connection. This class is a thus sharing
 * state singleton. All calls get the instance in their default constructors -
 * (cookies, server url).
 *
 * Some simple methods are implemented to get commonly used paths.
 *
 */
public class RestConnector {

	private static String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/78.0.3904.108 Safari/537.36";

	// Creating a BasicCookieStore object
	private BasicCookieStore cookieStore;
	private CloseableHttpClient client;

	public RestConnector init(boolean isFollowRedirect)
			throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException {

		// Creating an HttpClientBuilder object
		HttpClientBuilder clientbuilder = HttpClients.custom();

		cookieStore = new BasicCookieStore();
		clientbuilder = clientbuilder.setDefaultCookieStore(cookieStore);

		// CookieSpecs.STANDARD is the RFC 6265 compliant policy
		RequestConfig requestConfig = RequestConfig.custom().setCookieSpec("SomeString").build();
		clientbuilder = clientbuilder.setDefaultRequestConfig(requestConfig);

		// Create SSL Context here
		SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, new TrustStrategy() {
			@Override
			public boolean isTrusted(final X509Certificate[] chain, final String authType) throws CertificateException {
				return true;
			}
		}).build();

		SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
		HttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
				.setSSLSocketFactory(sslsf).build();
		clientbuilder = clientbuilder.setConnectionManager(connectionManager);

		if (!isFollowRedirect) {
			clientbuilder = clientbuilder.disableRedirectHandling();
		}

		client = clientbuilder.build();

		return this;
	}

	private RestConnector() {
	}

	public void close() throws IOException {
		client.close();
	}

	private static RestConnector instance = new RestConnector();

	public static RestConnector getInstance() {
		return instance;
	}

	public ClassicHttpResponse httpPost(String url, Map<String, String> queryMap, StringEntity data,
			Map<String, String> headers) throws Exception {

		String urlToCall = getURL(url, queryMap);
		Log.debug("Post URL : " + urlToCall);

		// Get Request
		HttpPost request = new HttpPost(urlToCall);

		// Setting form data, if available
		if (null != data) {
			Log.debug("Details of data Sending : " + data.toString());
			request.setEntity(data);
		}

		if (null == headers)
			headers = new HashMap<String, String>();

		if (!headers.containsKey("User-Agent"))
			headers.put("User-Agent", userAgent);

		// Setting any custom headers
		for (Map.Entry<String, String> entry : headers.entrySet()) {
			request.removeHeaders(entry.getKey());
			request.addHeader(entry.getKey(), entry.getValue());
		}

		// Call API
		Log.debug("Sending Cookies : " + getCookieString());
		ClassicHttpResponse serverResponse = client.execute(request);
		// updateCookies(uri.getHost(), serverResponse);
		return serverResponse;
	}

	public ClassicHttpResponse httpPut(String url, StringEntity data, Map<String, String> headers) throws Exception {

		String urlToCall = getURL(url, null);
		Log.debug("Put URL : " + urlToCall);

		// Get Request
		HttpPut request = new HttpPut(urlToCall);

		// Setting form data, if available
		if (null != data) {
			request.setEntity(data);
		}

		if (null == headers)
			headers = new HashMap<String, String>();

		if (!headers.containsKey("User-Agent"))
			headers.put("User-Agent", userAgent);

		// Setting any custom headers
		for (Map.Entry<String, String> entry : headers.entrySet()) {
			request.addHeader(entry.getKey(), entry.getValue());
		}

		// Call API
		Log.debug("Sending Cookies : " + getCookieString());
		ClassicHttpResponse serverResponse = client.execute(request);
		// updateCookies(uri.getHost(), serverResponse);
		return serverResponse;
	}

	public ClassicHttpResponse httpGet(String url, Map<String, String> queryMap, Map<String, String> headers)
			throws Exception {

		String urlToCall = getURL(url, queryMap);
		Log.debug("GET URL : " + urlToCall);
		HttpGet request = new HttpGet(urlToCall);

		if (null == headers)
			headers = new HashMap<String, String>();

		if (!headers.containsKey("User-Agent"))
			headers.put("User-Agent", userAgent);

		// Setting any custom headers
		for (Map.Entry<String, String> entry : headers.entrySet()) {
			request.addHeader(entry.getKey(), entry.getValue());
		}

		// Call API
		Log.debug("Sending Cookies : " + getCookieString());
		ClassicHttpResponse serverResponse = client.execute(request);
		// updateCookies(uri.getHost(), serverResponse);
		return serverResponse;
	}

	public String getCookieString() {

		StringBuilder sb = new StringBuilder();

		List<Cookie> cookiList = cookieStore.getCookies();

		for (Cookie cookie : cookiList) {
			if (sb.length() != 0) {
				sb.append(";");
			}

			sb.append(cookie.getName() + "=" + cookie.getValue());
		}

		return sb.toString();
	}

	private String getURL(String url, Map<String, String> queryMap) throws URISyntaxException {

		String urlToCall = url;
		if (null != queryMap && !queryMap.isEmpty()) {
			String queryParam = null;
			for (Map.Entry<String, String> entry : queryMap.entrySet()) {
				if (null != queryParam) {
					queryParam = queryParam + "&" + entry.getKey() + "=" + entry.getValue();
				} else {
					queryParam = entry.getKey() + "=" + entry.getValue();
				}
			}

			urlToCall = urlToCall + "?" + queryParam;
		}

		return urlToCall;
	}
}
