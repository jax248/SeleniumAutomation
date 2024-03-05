package com.csf.base;

import java.util.ResourceBundle;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Protocol;
import com.csf.constants.Global;
import com.csf.reporter.Log;
import com.csf.reporter.SAFReporter;
import com.csf.utils.CommonUtils;

public abstract class BaseTest {

	public static ResourceBundle globalProperties;

	// variables for ExtentReport
	public static ExtentReports extentReports;
	public static ExtentSparkReporter sparkReporter;

	public static ThreadLocal<SAFReporter> threadSAFReporter = new ThreadLocal<SAFReporter>();

	public static SAFReporter getSAFReporter() {
		return threadSAFReporter.get();
	}

	public static void setSAFReporter(SAFReporter safReporter) {
		threadSAFReporter.set(safReporter);
	}

	protected void loadGlobalProperties() throws Exception {

		if (null == globalProperties) {

			Log.debug("Loading Global properties");
			globalProperties = ResourceBundle.getBundle("global");

			Global.browserName = System.getProperty("browserName");
			if (null == Global.browserName || Global.browserName.isEmpty()) {
				Global.browserName = globalProperties.getString("browserName");
			}
			Log.debug("Browser set as : " + Global.browserName);

			if (null == Global.browserName || Global.browserName.isEmpty()) {
				throw new Exception("Browser name not found. Please update global properties file.");
			}

			Global.timeOutInSec = Integer.parseInt(globalProperties.getString("time_out"));

			if (globalProperties.getString("isTakeEveryStepScreenshot").equals("true"))
				Global.isTakeEveryStepScreenshot = true;

			if (globalProperties.getString("isDebugMode").equals("true")) {
				Log.debug("Setting Debug Mode to true.");
				Global.isDebugMode = true;
			}
			
			Global.environmentName = globalProperties.getString("environment");
		} else {
			Log.debug("Global Properties are already loaded...");
		}
	}

	protected void setupLogFolder() throws Exception {

		Global.outputFolderPath = CommonUtils.getCurrentExecutionStartPath();

		Global.outputFolderPath = Global.outputFolderPath + "/ExecutionOutput/"
				+ CommonUtils.getDate(0, "yyyy_MM_dd_HH_mm_ss");
		Global.logFolderPath = Global.outputFolderPath + "/Logs/";
		System.setProperty("csfLogFilePath", Global.logFolderPath);

		Log.debug("Output Folder Path : " + Global.outputFolderPath);
		Log.debug("Log Folder Path : " + Global.logFolderPath);
	}

	protected void setupOutputFolders() throws Exception {

		Global.screenshotFolderPath = Global.outputFolderPath + "/Screenshots/";

		Log.debug("Screenshot Folder Path : " + Global.screenshotFolderPath);
		Log.debug("Extent (SPARK) report Path : " + Global.outputFolderPath + "/index.html");
	}

	public static void initializeExtentReporter() {
		if (extentReports == null) {

			Log.info("Initializing SPARK extent reports. Path : " + Global.outputFolderPath);
			extentReports = new ExtentReports();
			sparkReporter = new ExtentSparkReporter(Global.outputFolderPath);

			sparkReporter.config().setDocumentTitle("Test Status Report");
			sparkReporter.config().setReportName("Automation Execution Report");
			sparkReporter.config().setProtocol(Protocol.HTTPS);
			sparkReporter.config().setJs("js-string");
			sparkReporter.config().setEncoding("utf-8");
			sparkReporter.config().setTimelineEnabled(true);
			sparkReporter.config().setCss("css-string");

			extentReports.attachReporter(sparkReporter);
			Log.info("Extent reports initialized successfully");
		} else {
			Log.info("Extent is already initialized");
		}
	}
}