package com.csf.base.listeners;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.testng.IRetryAnalyzer;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.TestListenerAdapter;

import com.csf.base.BaseAPITest;
import com.csf.base.BaseSeleniumTest;
import com.csf.reporter.Log;
import com.csf.reporter.SAFReporter;

public class TestResultsAnalyzer extends TestListenerAdapter {

	@Override
	public void onStart(ITestContext testContex) {
		super.onStart(testContex);
	}

	@Override
	public void onTestFailure(ITestResult result) {

		if (result.getMethod().getRetryAnalyzer(result) != null) {
			IRetryAnalyzer retryAnalyzer = result.getMethod().getRetryAnalyzer(result);
			if (retryAnalyzer instanceof TestRetryAnalyzer) {
				TestRetryAnalyzer testRetryAnalyzer = (TestRetryAnalyzer) retryAnalyzer;
				if (testRetryAnalyzer.isRetryAvailable(result)) {
					result.setStatus(ITestResult.SKIP);
				}
			}

			Reporter.setCurrentTestResult(result);
		}

		super.onTestFailure(result);

		String msg = "\n:: Failed Test Method :: " + result.getMethod() + "\n";
		Throwable t = result.getThrowable();
		if (null != t)
			Log.error(msg, t);
		else
			Log.error(msg);

		SAFReporter safReporter = null;
		try {

			safReporter = BaseSeleniumTest.getSAFReporter();
			if (null == safReporter) {
				safReporter = BaseAPITest.getSAFReporter();
			}
			if (null != t)
				safReporter.failWithScreenshot("Execution Failed.", t);
			else
				safReporter.failWithScreenshot("Execution Failed.");

		} catch (Exception e) {

			Log.error("Screenshot capture failed. Execution Failed.", e);
			if (safReporter != null)
				safReporter.fail("Screenshot capture failed. Execution Failed.", e);
		}
	}

	@Override
	public void onTestSuccess(ITestResult result) {

		super.onTestSuccess(result);
		Log.info(":: Passed Test Method :: " + result.getMethod());
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		super.onTestSkipped(result);
		Log.error(":: Skipped Test Method :: " + result.getMethod());

		SAFReporter safReporter = null;

		try {

			safReporter = BaseSeleniumTest.getSAFReporter();
			if (null == safReporter) {
				safReporter = BaseAPITest.getSAFReporter();
			}
			if (null != safReporter) {
				safReporter.skipWithScreenshot("Execution Skipped.", result.getThrowable());
			} else {
				Log.error("Execution Skipepd before initializing Extent reports.", result.getThrowable());
			}
		} catch (Exception e) {

			Log.warn(e.getMessage(), e);
			if (safReporter != null)
				safReporter.skip("Screenshot capture failed. Execution Skipped.");
		}
	}

	/**
	 * This will be called after each finished test case. We are checking for
	 * duplicate entries of test cases (may come while using retry option of TestNG)
	 * and then deleting duplicate test result based on priority :
	 * ::::::::::::::::::::::::::::::::::<br/>
	 * Run 1| Run 2| Result to be kept<br/>
	 * ::::::::::::::::::::::::::::::::::<br/>
	 * Skip | Fail | Fail<br/>
	 * Skip | Pass | Pass<br/>
	 * Fail | Skip | Fail<br/>
	 * Fail | Pass | Pass<br/>
	 * Skip | Skip | Skip<br/>
	 * Fail | Fail | Fail<br/>
	 */
	@Override
	public void onFinish(ITestContext testContext) {

		int passTestCount = testContext.getPassedTests().size();
		int failTestCount = testContext.getFailedTests().size();
		int skippedTestCount = testContext.getSkippedTests().size();
		int totalTest = passTestCount + failTestCount + skippedTestCount;

		/** Duplicate test removal logic start **/

		// List of test results which we will delete later
		List<ITestResult> testsToBeRemoved = new ArrayList<ITestResult>();

		// collect all id's from passed test
		Set<Integer> passedTestIds = new HashSet<Integer>();
		for (ITestResult passedTest : testContext.getPassedTests().getAllResults()) {
			passedTestIds.add(getId(passedTest));
		}

		Set<Integer> failedTestIds = new HashSet<Integer>();
		for (ITestResult failedTest : testContext.getFailedTests().getAllResults()) {

			// id = class + method + dataprovider
			int failedTestId = getId(failedTest);

			// if we saw this test as a failed test before we mark as to be
			// deleted or delete this failed test if there is at least one
			// passed version
			if (failedTestIds.contains(failedTestId) || passedTestIds.contains(failedTestId)) {
				testsToBeRemoved.add(failedTest);
			} else {
				failedTestIds.add(failedTestId);
			}
		}

		// finally delete all failed tests that are marked
		for (Iterator<ITestResult> iterator = testContext.getFailedTests().getAllResults().iterator(); iterator
				.hasNext();) {
			ITestResult testResult = iterator.next();
			if (testsToBeRemoved.contains(testResult)) {
				iterator.remove();
			}
		}

		Set<Integer> skippedTestIds = new HashSet<Integer>();
		testsToBeRemoved.clear();
		for (ITestResult skippedTest : testContext.getSkippedTests().getAllResults()) {

			// id = class + method + dataprovider
			int skippedTestId = getId(skippedTest);

			// if we saw this test as a skipped test before we mark as to be
			// deleted or delete this skipped test if there is at least one
			// passed/failed version
			if (skippedTestIds.contains(skippedTestId) || passedTestIds.contains(skippedTestId)
					|| failedTestIds.contains(skippedTestId)) {
				testsToBeRemoved.add(skippedTest);
			} else {
				skippedTestIds.add(skippedTestId);
			}
		}

		// finally delete all skipped tests that are marked
		for (Iterator<ITestResult> iterator = testContext.getSkippedTests().getAllResults().iterator(); iterator
				.hasNext();) {
			ITestResult testResult = iterator.next();
			if (testsToBeRemoved.contains(testResult)) {
				iterator.remove();
			}
		}

		/** Duplicate test removal logic end **/

		super.onFinish(testContext);

		passTestCount = testContext.getPassedTests().size();
		failTestCount = testContext.getFailedTests().size();
		skippedTestCount = testContext.getSkippedTests().size();
		totalTest = passTestCount + failTestCount + skippedTestCount;

		Log.info("\n\n::::::::::- Current Execution Status ::::::::::::-\nTotal : " + totalTest + " | Passed : "
				+ passTestCount + " | Failed : " + failTestCount + " | Skipped : " + skippedTestCount
				+ "\n::::::::::::::::::::::::::::::::::::::::::::::::::\n");
	}

	/**
	 * Get unique test ID (integer) for the test result passed based on class name,
	 * method name and parameters
	 * 
	 * @param result
	 * @return unique test ID
	 */
	private static int getId(ITestResult result) {

		String className = result.getTestClass().getName();
		int classNameHash = className.hashCode();
		// Log.debug("Class Name '" + className + "' and Hash : " + classNameHash);

		String methodName = result.getMethod().getMethodName();
		int methodNameHash = methodName.hashCode();
		// Log.debug("Method Name '" + methodName + "' and Hash : " + methodNameHash);

		int paramHash = 0;
		if (result.getParameters() != null) {
			Object[] paramArray = result.getParameters();
			for (Object obj : paramArray) {
				if (obj instanceof String) {
					String strObj = (String) obj;
					int strHash = strObj.hashCode();
					paramHash = paramHash + strHash;
					// Log.debug("String Param : " + strObj + ", Hash : " + strHash);
				} else {
					int objHash = obj.hashCode();
					paramHash = paramHash + objHash;
					// Log.debug("Object Param Class : " + obj.getClass() + ", Value : " + obj + ",
					// Hash : " + objHash);
				}
			}
		}
		// Log.debug("Param Hash : " + paramHash);

		int id = classNameHash;
		id = 31 * id + methodNameHash;
		id = 31 * id + paramHash;

		// Log.debug("Curretn test ID : " + id);
		return id;
	}
}
