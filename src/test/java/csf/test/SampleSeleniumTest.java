package csf.test;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import com.csf.base.BaseSeleniumTest;
import com.csf.reporter.SAFReporter;

import csf.pages.selenium.GoogleSearchPage;

public class SampleSeleniumTest extends BaseSeleniumTest {

	@Test
	public void googleTest() throws Exception {

		String TestCaseName = "Sample Selenium Test";

		// Get Reporter Instance
		SAFReporter cReporter = getSAFReporter();
		cReporter.createTest(TestCaseName);

		// Get Driver
		WebDriver driver = getDriver();

		GoogleSearchPage gsPage = new GoogleSearchPage(driver);
		gsPage.get();
		cReporter.info("Google Launched");

		gsPage.searchText(gsPage.getPageData("Search Text"));
	}

}
