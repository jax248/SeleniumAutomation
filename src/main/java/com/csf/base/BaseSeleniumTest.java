package com.csf.base;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import org.apache.logging.log4j.ThreadContext;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestNGMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;

import com.csf.constants.Global;
import com.csf.reporter.Log;
import com.csf.reporter.SAFReporter;
import com.csf.utils.CommonUtils;

public abstract class BaseSeleniumTest extends BaseTest {

	private static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<WebDriver>();

	private static HashMap<String, Object> featureContext = new HashMap<String, Object>();
	private static ThreadLocal<HashMap<String, Object>> scenarioContext = new ThreadLocal<HashMap<String, Object>>();

	public static WebDriver getDriver() {
		return threadDriver.get();
	}

	public static HashMap<String, Object> getFeatureContext() {
		return featureContext;
	}

	public static HashMap<String, Object> getScenarioContext() {
		return scenarioContext.get();
	}

	public static void setFeatureContext(HashMap<String, Object> featureContextValue) {
		featureContext = featureContextValue;
	}

	public static void setScenarioContext(HashMap<String, Object> scenarioContextValue) {
		scenarioContext.set(scenarioContextValue);
	}

	@BeforeSuite(alwaysRun = true)
	public void beforeSuiteSelenium() throws Exception {

		setupLogFolder();
		Log.debug("In Before suite - Selenium Test");

		Log.info("Loding global properties");
		loadGlobalProperties();

		Log.info("Setup output folders");
		setupOutputFolders();

		Log.info("Initialize extent reporter");
		initializeExtentReporter();

		if (Global.browserName.equalsIgnoreCase("CHROME") || Global.browserName.equalsIgnoreCase("HEADLESSCHROME")) {
			Log.debug("Starting chrome service");
			WebDriverFactory.startChromeService();
		}

		Log.debug("Initializing feature context");
		HashMap<String, Object> featureC = new HashMap<String, Object>();
		setFeatureContext(featureC);

		Log.debug("Clearing TEMP directory");
		CommonUtils.clearSystemTempDirectory();
	}

	@AfterSuite(alwaysRun = true)
	public void afterSuiteSelenium() {

		Log.debug("In After suite - Selenium Test");

		extentReports.flush();

		Log.debug("Clearing feature context");
		HashMap<String, Object> featureC = new HashMap<String, Object>();
		setFeatureContext(featureC);

		try {
			Log.debug("Closing Chrome driver service");
			WebDriverFactory.stopChromeService();
		} catch (IOException e) {
			Log.error("Error stopping chrome service.", e);
		}
	}

	@BeforeTest(alwaysRun = true)
	public void beforeTestSelenium(ITestContext context) throws Exception {

		Log.debug("In Before Test - Selenium Test");

		if (Global.isDebugMode) {
			Log.info("Removing functionality for Retrying failed tests");
			for (ITestNGMethod testNGMethod : context.getAllTestMethods()) {
				testNGMethod.setRetryAnalyzerClass(null);
			}
		}
	}

	@BeforeMethod(alwaysRun = true)
	public void beforeMethodSelenium() throws Exception {

		Log.debug("In Before Method - Selenium Test");

		if (Global.browserName != null) {

			Log.debug("Initializing driver for browser : " + Global.browserName);
			WebDriver driver = startWebDriverClient(Global.browserName);
			threadDriver.set(driver);

			Log.info("Initializing extent reports...");
			SAFReporter safReporter = new SAFReporter(driver, extentReports, Global.isTakeEveryStepScreenshot);
			setSAFReporter(safReporter);

		} else {
			throw new Exception("Browser name is not set!");
		}

		Log.debug("Initializing scenario context");
		HashMap<String, Object> scenarioC = new HashMap<String, Object>();
		setScenarioContext(scenarioC);
	}

	@AfterMethod(alwaysRun = true)
	public void afterMethodSelenium() throws Exception {

		Log.debug("In After Method - Selenium Test");

		Log.debug("Clearing scenario context");
		HashMap<String, Object> scenarioC = new HashMap<String, Object>();
		setScenarioContext(scenarioC);

		WebDriver driver = getDriver();
		if (null == driver) {
			Log.error("Not able to close browser. Got driver object as NULL!");
		} else {

			try {
				Alert alertBox = driver.switchTo().alert();
				String alertText = alertBox.getText();
				alertBox.accept();
				Log.error("Found open alert in after method : " + alertText);
			} catch (NoAlertPresentException e) {
				Log.debug("No alert present in After method");
			}
			if (!Global.isDebugMode) {
				Log.debug("Local WebDriver - Debug mode is set to false - Closing All open windows for current driver");
				Set<String> driverWindows = driver.getWindowHandles();
				int totalOpenWindows = driverWindows.size();
				Iterator<String> driverWindowIterator = driverWindows.iterator();
				int counter = 0;
				while (driverWindowIterator.hasNext()) {
					counter++;
					Log.debug("Closing driver window : " + counter + "/" + totalOpenWindows);
					String window = driverWindowIterator.next();
					driver.switchTo().window(window).close();
				}
			}
		}

		String formattedTime = CommonUtils.getDate(0, "HH:mm:ss");
		Log.debug("In afterMethod - Performing test cleanup , Closing webdriver instance\n"
				+ "End time         :       " + formattedTime
				+ "\n---------------------------------------------------------------------------------------------------\n"
				+

				"-----------------------------------------------------------------------------------------------------\n");

		ThreadContext.remove("logFilename");
	}

	/**
	 * This function Starts WebDriver client based on the given Browser
	 * 
	 * @param browser
	 * @throws InvalidBrowserException
	 * @throws Exception
	 */
	protected synchronized WebDriver startWebDriverClient(String browser) throws Exception {

		try {

			WebDriver driver = WebDriverFactory.getWebdriver(browser, null);
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(Global.timeOutInSec));

			return driver;

		} catch (Exception e) {
			Log.error(
					"Could not start a new session. Possible causes are: \n\t 1. If using, Selenium Grid is not proprly set up"
							+ "\n\t 2. Drivers path not mentioned correctly in properties file" + "\n\t 3. Browser name"
							+ " '" + browser + "' "
							+ "is invalid : Please give InternetExplorer,Chrome,Firefox or HeadlessChrome");
			throw e;
		}
	}
}