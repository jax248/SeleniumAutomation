package csf.pages.selenium;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import com.csf.base.BaseSeleniumPage;

public class GoogleSearchPage extends BaseSeleniumPage {

	String url;

	public GoogleSearchPage(WebDriver driver) throws Exception {

		super(driver);

		url = getPageData("Application URL");
	}

	public void searchText(String textToSearch) throws Exception {

		WebElement searchBoxElement = getPageElement("Search Box");
		setText(searchBoxElement, textToSearch);

		WebElement searchButtonElement = getPageElement("Search Button");
		click(searchButtonElement);
		waitForSeconds(5);
	}

	@Override
	protected void isLoaded() throws Error {
		String cURL = driver.getCurrentUrl();
		Assert.assertTrue(cURL.startsWith(url), "Not on Google Search page: " + url);
	}

	@Override
	protected void load() {
		driver.get(url);
		waitForPageLoad();
	}
}
