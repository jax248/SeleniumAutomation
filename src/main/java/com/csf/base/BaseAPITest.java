package com.csf.base;

import java.io.IOException;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import com.csf.reporter.Log;
import com.csf.reporter.SAFReporter;

public abstract class BaseAPITest extends BaseTest {

	@BeforeSuite(alwaysRun = true)
	public void beforeSuiteAPI() throws Exception {

		setupLogFolder();

		Log.info("In Before suite - API Test");

		Log.info("Loding global properties");
		loadGlobalProperties();

		Log.info("Setup output folder");
		setupOutputFolders();

		Log.info("Initialize extent reporter");
		initializeExtentReporter();
	}

	@BeforeMethod(alwaysRun = true)
	public void beforeMethodAPI() throws Exception {

		Log.info("In Before Method - API Test");

		Log.info("Initializing extent reports...");
		SAFReporter safReporter = new SAFReporter(extentReports);
		threadSAFReporter.set(safReporter);
	}

	@AfterSuite(alwaysRun = true)
	public void afterSuiteAPI() throws IOException {

		Log.info("In After Test - API Test");
		extentReports.flush();
	}
}