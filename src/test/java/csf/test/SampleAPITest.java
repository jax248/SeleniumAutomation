package csf.test;

import org.testng.annotations.Test;

import com.csf.base.BaseAPITest;
import com.csf.base.RestConnector;
import com.csf.reporter.SAFReporter;

import csf.pages.api.Employees;

public class SampleAPITest extends BaseAPITest {

	@Test
	public void googleTest() throws Exception {

		String TestCaseName = "Sample API Test";

		// Get Reporter Instance
		SAFReporter cReporter = getSAFReporter();
		cReporter.createTest(TestCaseName);

		RestConnector restCon = RestConnector.getInstance().init(false);

		Employees emp = new Employees(restCon);
		String empString = emp.getAllEmployees();
		System.out.println(empString);
	}

}
