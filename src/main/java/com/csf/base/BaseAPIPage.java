package com.csf.base;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.xml.sax.SAXException;

import com.csf.reporter.Log;
import com.csf.utils.CommonUtils;

public class BaseAPIPage {

	public RestConnector restCon;

	private static String apiXMLParentFolder = "PageXMLs\\API\\";
	private static String commonAPIXMLFileName = apiXMLParentFolder + "CommonAPIData.xml";

	protected Map<String, CSFAPIData> pageAPIDetails;
	protected Map<String, String> pageParameters;

	public BaseAPIPage(RestConnector restCon) throws ParserConfigurationException, SAXException, IOException {
		this.restCon = restCon;

		pageAPIDetails = new HashMap<String, CSFAPIData>();
		pageParameters = new HashMap<String, String>();

		loadAPIDetailsFromXML();
	}

	private void loadAPIDetailsFromXML() throws ParserConfigurationException, SAXException, IOException {

		SAXParserFactory factory = SAXParserFactory.newInstance();
		SAXParser saxParser = factory.newSAXParser();
		APIPageXMLHandlerSAX2 handler = new APIPageXMLHandlerSAX2();

		String commonAPIXMLPath = CommonUtils.getCanonicalPath(commonAPIXMLFileName);
		Log.debug("Common API Data XML File Path : " + commonAPIXMLPath);

		saxParser.parse(commonAPIXMLPath, handler);

		Map<String, CSFAPIData> commonPageAPIDetails = handler.getPageAPIDetails();
		Log.debug("Number of common APIs : " + commonPageAPIDetails.size());

		Map<String, String> commonParameters = handler.getPageParameters();
		Log.debug("Number of common parameters : " + commonParameters.size());

		// Load Page API
		String className = this.getClass().getSimpleName();
		String apiSpecificXMLFileName = apiXMLParentFolder + className + ".xml";
		String apiSpecificXMLPath = CommonUtils.getCanonicalPath(apiSpecificXMLFileName);
		Log.debug("API Specific XML File Path : " + apiSpecificXMLPath);

		handler = new APIPageXMLHandlerSAX2();
		saxParser.parse(apiSpecificXMLPath, handler);

		Map<String, CSFAPIData> pageSpecificAPIDetails = handler.getPageAPIDetails();
		Log.debug("Number of page APIs : " + pageSpecificAPIDetails.size());

		Map<String, String> pageSpecificParameters = handler.getPageParameters();
		Log.debug("Number of page parameters : " + pageSpecificParameters.size());

		Map<String, String> urlMap = new HashMap<String, String>();
		for (String key : commonPageAPIDetails.keySet()) {
			CSFAPIData apiData = commonPageAPIDetails.get(key);
			String url = apiData.getUrl();

			if (url.contains("{") && url.contains("}")) {
				// Get key in between {}
				String uKey = url;
				uKey = uKey.substring(uKey.indexOf("{") + 1);
				uKey = uKey.substring(0, uKey.indexOf("}"));

				// Fetch URL based on that key
				String uURL = urlMap.get(uKey);
				url = url.replace("{" + uKey + "}", uURL);

				// Update URL back to object
				apiData.setUrl(url);
			}
			urlMap.put(key, url);
		}

		for (String key : pageSpecificAPIDetails.keySet()) {
			CSFAPIData apiData = pageSpecificAPIDetails.get(key);
			String url = apiData.getUrl();

			if (url.contains("{") && url.contains("}")) {
				// Get key in between {}
				String uKey = url;
				uKey = uKey.substring(uKey.indexOf("{") + 1);
				uKey = uKey.substring(0, uKey.indexOf("}"));

				// Fetch URL based on that key
				String uURL = urlMap.get(uKey);
				url = url.replace("{" + uKey + "}", uURL);

				// Update URL back to object
				apiData.setUrl(url);
			}
			urlMap.put(key, url);
		}

		pageAPIDetails.putAll(commonPageAPIDetails);
		pageAPIDetails.putAll(pageSpecificAPIDetails);
		Log.debug("Final Number of APIs : " + pageAPIDetails.size());

		pageParameters.putAll(commonParameters);
		pageParameters.putAll(pageParameters);
		Log.debug("Final Number of parameters : " + pageParameters.size());
	}

	public String getParameter(String key) {

		return pageParameters.get(key);
	}

	public CSFAPIData getAPIDetails(String key) {

		return pageAPIDetails.get(key);
	}

	public boolean validateResponseOK(ClassicHttpResponse response) {

		return validateResponse(response, HttpStatus.SC_OK);
	}

	public boolean validateResponse(ClassicHttpResponse response, int httpStatus) {

		int statusCode = response.getCode();
		if (statusCode == httpStatus) {
			Log.debug("Got valid response : " + statusCode);
			return true;
		}

		Log.error("Got invalid response as : " + statusCode);
		return false;
	}

	public String getResponseString(ClassicHttpResponse response) throws ParseException, IOException {

		HttpEntity entity = response.getEntity();
		String responseString = EntityUtils.toString(entity, "UTF-8");
		return responseString;
	}
}
