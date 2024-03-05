package csf.pages.api;

import org.apache.hc.core5.http.ClassicHttpResponse;

import com.csf.base.BaseAPIPage;
import com.csf.base.CSFAPIData;
import com.csf.base.RestConnector;

public class Employees extends BaseAPIPage {

	String url;
	String method;

	public Employees(RestConnector restCon) throws Exception {

		super(restCon);
		CSFAPIData apiData = getAPIDetails("Get All Employees");
		url = apiData.getUrl();
		method = apiData.getUrl();
	}

	public String getAllEmployees() throws Exception {

		ClassicHttpResponse response = restCon.httpGet(url, null, null);

		if (!validateResponseOK(response)) {
			throw new Exception("Not able to fetch all employees from URL : " + url);
		}

		String responseString = getResponseString(response);
		return responseString;
	}
}
