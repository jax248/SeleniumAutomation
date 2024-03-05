package com.csf.base;

public class CSFAPIData {

	private String apiName;
	private String url;
	private String method;

	public CSFAPIData(String elementName, String url, String method) {
		this.apiName = elementName;
		this.setUrl(url);
		this.setMethod(method);
	}

	public String getAPIName() {
		return apiName;
	}

	public void setAPIName(String elementName) {
		this.apiName = elementName;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	@Override
	public String toString() {

		String str = "Element Name : " + apiName + "\n\tURL : " + url + "\n\tMethod : " + method;
		return str;
	}
}
