package com.csf.base.listeners;

import java.util.ArrayList;
import java.util.List;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.csf.base.BaseSeleniumTest;
import com.csf.reporter.Log;

public class TestRetryAnalyzer implements IRetryAnalyzer {

	private static List<Long> reExecutedTCList = new ArrayList<>();

	public boolean isRetryAvailable(ITestResult result) {
		long currentTestID = getId(result);
		if (reExecutedTCList.contains(currentTestID)) {
			Log.debug("Retry not available. This test already executed twice. ID : " + currentTestID);
			return false;
		} else {
			Log.debug("Retry available for this test. ID : " + currentTestID);
			return true;
		}
	}

	public boolean retry(ITestResult result) {
		long currentTestID = getId(result);
		if (isRetryAvailable(result)) {
			Log.debug("Re-trying test as its failed in first run. ID : " + currentTestID);

			/**
			 * Required as in case of retry of dependent method, tests are skipped after
			 * reading 1st run result
			 */
			result.getTestContext().getFailedTests().removeResult(result);
			result.getTestContext().getSkippedTests().removeResult(result);

			BaseSeleniumTest.getSAFReporter().removeTestFromExtent();

			reExecutedTCList.add(currentTestID);
			return true;
		} else {
			Log.debug("Not re-trying test as its already executed twice. ID : " + currentTestID);
			return false;
		}
	}

	/**
	 * Get unique test ID (integer) for the test result passed based on class name,
	 * method name and parameters
	 * 
	 * @param result
	 * @return unique test ID
	 */
	private static long getId(ITestResult result) {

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
