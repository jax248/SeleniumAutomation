package com.csf.reporter;

import java.io.File;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.SkipException;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.csf.constants.Global;
import com.csf.utils.CommonUtils;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

public class SAFReporter {

	private ExtentReports eReports;
	private ExtentTest eTest;

	private WebDriver driver;
	private boolean isScreenshotEveryStep;
	private String tcName;

	private String ssFolderPath;

	private boolean isWithDriver;

	public SAFReporter(WebDriver driver, ExtentReports eReports, boolean isScreenshotEveryStep) {

		Log.info("Initializing SAF reporter");

		this.driver = driver;
		this.eReports = eReports;
		this.isScreenshotEveryStep = isScreenshotEveryStep;
		isWithDriver = true;
	}

	public SAFReporter(ExtentReports eReports) {

		Log.info("Initializing SAF reporter");

		this.eReports = eReports;
		isWithDriver = false;
	}

	public ExtentTest createTest(String testCaseName) throws Exception {

		this.tcName = testCaseName;

		Log.startTestCase(testCaseName);
		eTest = eReports.createTest(testCaseName);

		if (isWithDriver) {
			testCaseName = testCaseName.replaceAll("[^a-zA-Z0-9]", "_");
			String folderName = testCaseName.replaceAll("_+", "_");

			if (folderName.length() > 50) {
				folderName = folderName.substring(0, 50);
				folderName = folderName + "_" + CommonUtils.getRandomString(20);
			}

			int noOfSubDirPresent = 0;
			File dir = new File(Global.screenshotFolderPath);

			if (dir.exists()) {

				int count = 0;
				for (File file : dir.listFiles()) {
					if (file.isDirectory() && file.getName().contains(folderName)) {
						count++;
					}
				}
				noOfSubDirPresent = count;
			}

			noOfSubDirPresent++;

			ssFolderPath = System.getProperty("screenshot.directory") + File.separatorChar + folderName + "_"
					+ noOfSubDirPresent + File.separatorChar;

			String[][] modeData = { { "Mode : " }, { "Selenium Driver" } };
			Markup m = MarkupHelper.createTable(modeData);
			eTest.info(m);

			InetAddress inetAdd;
			String hostName = "NA";
			String ipAdd = "NA";
			try {
				inetAdd = InetAddress.getLocalHost();
				hostName = inetAdd.getHostName();
				ipAdd = inetAdd.getHostAddress();

			} catch (UnknownHostException e) {
				Log.error(e);
			}

			String[][] systemDetailData = { { "Host Name", "Host IP Address", "OS", "Screen Dim" },
					{ hostName, ipAdd, Global.operatingSystem, Global.screenDim } };
			m = MarkupHelper.createTable(systemDetailData);
			eTest.info(m);

			String[][] browserDetailData = { { "WebDriver Version", "Browser Name", "Browser Version", "Browser Dim" },
					{ Global.webDriverVersion, Global.browserName, Global.browserVersion, Global.browserDim } };
			m = MarkupHelper.createTable(browserDetailData);
			eTest.info(m);
		} else {
			String[][] modeData = { { "Mode : ", "Rest API" } };
			Markup m = MarkupHelper.createTable(modeData);
			eTest.info(m);
		}

		return eTest;
	}

	public String endCurrentTest() {
		Log.endTestCase(tcName);
		return tcName;
	}

	public void removeTestFromExtent() {
		eReports.removeTest(eTest);
	}

	public void log(Status status, String message, Throwable throwable, boolean isTakeScrrenshot) {

		if (null == eTest) {
			Log.error("Extent not initialized. May be test failed before that! Error message : " + message, throwable);
			return;
		}

		Log.debug("Extent e-Test is not null.");
		Log.debug("Extent Status : " + status);
		Log.debug("Extent Message : " + message);
		Log.debug("Extent Throwable null? : " + (throwable == null ? "Yes" : "No"));
		Log.debug("Extent Take screenshot? : " + isTakeScrrenshot);

		try {
			if (isWithDriver && (isScreenshotEveryStep || isTakeScrrenshot)) {

				String screenshotPath = captureScreenshot();

				if (null != screenshotPath) {
					Path ssPath = Paths.get(screenshotPath);
					Path outputPath = Paths.get(System.getProperty("output.directory"));
					Path relativePath = outputPath.relativize(ssPath);
					screenshotPath = relativePath.toString();
					if (null == message) {
						if (null == throwable)
							eTest.log(status, "No message and no throwable!",
									MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
						else
							eTest.log(status, throwable,
									MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
					} else {
						eTest.log(status, message,
								MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
					}
				} else {
					if (null == message) {
						if (null == throwable)
							eTest.log(status, "No message and no throwable! :: Screenshot path not found. Check logs!");
						else
							eTest.log(status, throwable);
					} else
						eTest.log(status, message + " :: Screenshot path not found. Check logs!");
				}
			} else {
				if (null == message) {
					if (null == throwable)
						eTest.log(status, "No message and no throwable!");
					else
						eTest.log(status, throwable);
				} else
					eTest.log(status, message);
			}
		} catch (Exception e) {
			Log.error("Exception while writing data in SAF Reporter", e);
			eTest.log(status, e);
		}
	}

	public void fail(String string) {
		log(Status.FAIL, string, null, false);
		Log.error(string);
	}

	public void fail(String string, Throwable t) {
		log(Status.FAIL, string, t, false);
		Log.error(string, t);
	}

	public void fail(String string, Throwable t, boolean isFailTestCase) {
		log(Status.FAIL, string, t, isFailTestCase);
		Log.error(string);
		if (isFailTestCase)
			Assert.fail(string);
	}

	public void fail(String string, boolean isFailTestCase) {
		fail(string, null, isFailTestCase);
	}

	public void failWithScreenshot(String string) {
		log(Status.FAIL, string, null, true);
		Log.error(string);
	}

	public void failWithScreenshot(String string, Throwable t) {
		log(Status.FAIL, null, t, true);
		Log.error(string, t);
	}

	public void pass(String string) {
		log(Status.PASS, string, null, false);
		Log.info(string);
	}

	public void warning(String string) {
		eTest.warning(string);
		Log.warn(string);
	}

	public void info(String string) {
		eTest.info(string);
		Log.info(string);
	}

	public void info(Map<String, String> dataMap) {

		int dateCount = dataMap.size();

		String[][] data = new String[dateCount][2];

		Iterator<String> keyIterator = dataMap.keySet().iterator();
		int rowCounter = 0;
		while (keyIterator.hasNext()) {
			String key = keyIterator.next();
			String value = dataMap.get(key);

			data[rowCounter][0] = key;
			data[rowCounter][1] = value;
			rowCounter++;
		}

		Markup m = MarkupHelper.createTable(data);
		eTest.info(m);
	}

	public void error(String string) {
		log(Status.FAIL, string, null, false);
		Log.error(string);
	}

	public void skip(String string, Throwable t, boolean isSkipTestCase) {
		log(Status.SKIP, string, t, isSkipTestCase);
		Log.warn(string);
		if (isSkipTestCase)
			throw new SkipException(string);
	}

	public void skip(String string, boolean isSkipTestCase) {
		skip(string, null, isSkipTestCase);
	}

	public void skip(String string) {
		skip(string, null, false);
	}

	public void skipWithScreenshot(String string, Throwable t) {
		skip(string, t, false);
	}

	private String captureScreenshot() {

		try {

			File folders = new File(ssFolderPath);
			if (!folders.exists()) {
				folders.mkdirs();
			}

			File dir = new File(ssFolderPath);
			if (!dir.exists()) {
				Log.error("Not able to create Screen Shot folder path : " + dir);
				return null;
			}

			int count = 0;
			for (File file : dir.listFiles()) {
				if (file.isFile() && file.getName().endsWith(".jpg")) {
					count++;
				}
			}

			int imageCount = count + 1;

			String screenShotFilePath = ssFolderPath + File.separator + "Step_" + imageCount + ".jpg";

			if (Global.browserName.toLowerCase().contains("headless")) {
				Log.info("Not taking full page screenshot as browser type is : " + Global.browserName);
				File scrFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
				File screenShotFile = new File(screenShotFilePath);
				FileUtils.copyFile(scrFile, screenShotFile);
			} else {
				Log.info("Taking full page screenshot as browser type is : " + Global.browserName);
				Screenshot screenshot = new AShot().shootingStrategy(ShootingStrategies.viewportPasting(1000))
						.takeScreenshot(driver);
				ImageIO.write(screenshot.getImage(), "jpg", new File(screenShotFilePath));
			}

			File screenShotFile = new File(screenShotFilePath);
			return screenShotFile.getCanonicalPath();
		} catch (

		Exception ex) {
			Log.error("Screenshot capture failed.", ex);
			return null;
		}
	}
}
