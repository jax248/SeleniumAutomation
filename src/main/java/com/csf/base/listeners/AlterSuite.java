package com.csf.base.listeners;

import java.util.List;

import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlSuite;

import com.csf.reporter.Log;

public class AlterSuite implements IAlterSuiteListener {

	private int minThreadCount = 1;
	private int maxThreadCount = 12;
	private int maxThreadCountGrid = 100;

	@Override
	public void alter(List<XmlSuite> suites) {

		Log.info("Altering suite to add dynamic thread count before executions!");
		String dynamicThreadCountString = System.getenv("thread.count");
		String isGridExecution = System.getProperty("isGridExecution");
		if (null != isGridExecution && !isGridExecution.isEmpty()) {

			for (XmlSuite suite : suites) {

				int originalTC = suite.getThreadCount();
				if (originalTC > 1) {
					suite.setDataProviderThreadCount(maxThreadCountGrid);
					suite.setThreadCount(maxThreadCountGrid);
					Log.info("Grid - Execution - Original thread count was : " + originalTC
							+ " : Updated thread count and Data provider thread count to : " + maxThreadCountGrid);
				} else {
					Log.info("Grid - Execution - Not updating thread count as original thread count is mentioned as "
							+ originalTC + ". Suite name " + suite.getName());
				}
			}
		} else {
			if (null != dynamicThreadCountString && !dynamicThreadCountString.isEmpty()) {

				int dynamicThreadCountInt = -1;
				try {
					dynamicThreadCountInt = Integer.parseInt(dynamicThreadCountString);
				} catch (NumberFormatException e) {
					Log.error("Not able to set dynamic thread value. Input is not a integer.", e);
					return;
				}

				if (dynamicThreadCountInt < minThreadCount || dynamicThreadCountInt > maxThreadCount) {
					Log.error("Invalid value for dynamic thread count. Please mentione value between 1 and 10.");
					return;
				}

				for (XmlSuite suite : suites) {

					int originalTC = suite.getThreadCount();
					if (originalTC > 1) {
						suite.setDataProviderThreadCount(dynamicThreadCountInt);
						suite.setThreadCount(dynamicThreadCountInt);
						Log.info("Original thread count was : " + originalTC
								+ " : Updated thread count and Data provider thread count to : "
								+ dynamicThreadCountInt);
					} else {
						Log.info("Not updating thread count as original thread count is mentioned as " + originalTC
								+ ". Suite name " + suite.getName());
					}
				}
			} else {
				Log.info(
						"Dynamic thread count not declared in system variables. Kindly declare integer value in environment variable 'thread.count' if you want to use this feature.");
			}
		}
	}
}
