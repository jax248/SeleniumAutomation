package com.csf.base;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.csf.constants.Global;
import com.csf.reporter.Log;

import io.github.bonigarcia.wdm.WebDriverManager;

public class WebDriverFactory extends BaseTest {

	private static ChromeDriverService chromeDriverService;

	/**
	 * This function initialize a WebDriver object using on the Browser type and
	 * remoteServerUrl
	 * 
	 * @param browserType
	 * @param remoteServerUrl
	 * @return RemoteWebdriver
	 * @throws Exception
	 */
	public static synchronized WebDriver getWebdriver(String browserType, URL remoteServerUrl) throws Exception {

		Log.info("Browser type is:" + browserType);
		WebDriver webdriver = null;
		
		Log.info("Initializing " + browserType + " driver");

		switch (browserType.toLowerCase()) {

		case "chrome":
		case "headlesschrome":
		case "headless chrome":
			
			ChromeOptions cOptions = new ChromeOptions();
			cOptions.addArguments("--no-sandbox");
			cOptions.addArguments("--disable-dev-shm-usage");
			cOptions.addArguments("--disable-extensions");
			cOptions.addArguments("--disable-notifications");
			cOptions.addArguments("--enable-automation");
			cOptions.addArguments("--disable-save-password-bubble");
			cOptions.addArguments("--allow-insecure-localhost");
			cOptions.addArguments("--ignore-certificate-errors");

			cOptions.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);

			Map<String, Object> prefs = new HashMap<String, Object>();
			prefs.put("credentials_enable_service", false);
			prefs.put("profile.password_manager_enabled", false);
			prefs.put("profile.default_content_settings.popups", 0);

			if (browserType.equalsIgnoreCase("headlesschrome")) {
				// browserType = "Headless Chrome";
				cOptions.addArguments("--headless");
				cOptions.addArguments("--window-size=1382,754");
			}

			prefs.put("download.prompt_for_download", false);
			prefs.put("download.download_restrictions", 0);
			prefs.put("download.directory_upgrade", true);
			prefs.put("download.safebrowsing.enabled", false);
			prefs.put("download.safebrowsing.disable_download_protection", true);

			cOptions.setExperimentalOption("prefs", prefs);

			if (null != remoteServerUrl) {

				Log.info("Starting remote web driver for Chrome");
				webdriver = new RemoteWebDriver(remoteServerUrl, cOptions);
			} else {

				webdriver = new ChromeDriver(chromeDriverService, cOptions);
			}
			break;

		default:
			throw new Exception("Unable to instantiate new webDriver. Unrecognised browser identifier. " + browserType);
		}

		Log.info("Maximizing browser window");
		webdriver.manage().window().maximize();

		Log.info("Fetching Execution environment details");
		Capabilities cap = ((RemoteWebDriver) webdriver).getCapabilities();
		Global.operatingSystem = cap.getPlatformName().toString();
		String webDriverVersion = "NA";

		switch (browserType.toLowerCase()) {
		case "internetexplorer":
		case "ie":
			break;
		case "firefox":
			break;
		case "chrome":
		case "headlesschrome":
		case "headless chrome":
			@SuppressWarnings("unchecked")
			Map<String, String> chromeMap = (Map<String, String>) cap.getCapability("chrome");
			webDriverVersion = chromeMap.get("chromedriverVersion");
			webDriverVersion = webDriverVersion.split("\\s+")[0];
			break;
		case "edge":
			break;
		default:
			throw new Exception("Unable to get web driver version from new webDriver. Unrecognised browser identifier. "
					+ browserType);
		}

		Global.webDriverVersion = webDriverVersion;
		Global.browserVersion = cap.getBrowserVersion().toString();
		Global.browserDim = webdriver.manage().window().getSize().toString();

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		double screenH = screenSize.getHeight();
		double screenW = screenSize.getWidth();
		Global.screenDim = "(" + screenW + "," + screenH + ")";

		Log.info("\n******** Execution Environment Info ********" + "\nOS Name : " + Global.operatingSystem
				+ "\nScreen Resolution : " + Global.screenDim + "\nWebDriver Version : " + Global.webDriverVersion
				+ "\nBrowser Name : " + browserType + "\nBrowser Version : " + Global.browserVersion
				+ "\nBrowser dimensions : " + Global.browserDim + "\n******************************************");

		return webdriver;
	}

	public static void startChromeService() throws Exception {

		if (null == chromeDriverService) {
			Log.info("Initializing chrome driver service");
			WebDriverManager wdm = WebDriverManager.chromedriver();
			wdm.setup();
			
			String chromeDriverPath = wdm.getDownloadedDriverPath();
			Log.info("Chrome driver path : " + chromeDriverPath);
			chromeDriverService = new ChromeDriverService.Builder().usingDriverExecutable(new File(chromeDriverPath))
					.usingAnyFreePort().build();
		}

		Log.info("Starting chrome driver service");
		if (!chromeDriverService.isRunning()) {
			chromeDriverService.start();
			Log.info("Chrome driver service started");
		} else {
			Log.info("Chrome driver service already started");
		}
	}

	public static void stopChromeService() throws IOException {

		if (!Global.isDebugMode && null != chromeDriverService && chromeDriverService.isRunning()) {
			Log.info("Stopping chrome driver service");
			chromeDriverService.stop();
		}
	}
}
