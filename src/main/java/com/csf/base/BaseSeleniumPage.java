package com.csf.base;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.InvalidCookieDomainException;
import org.openqa.selenium.InvalidElementStateException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.NotFoundException;
import org.openqa.selenium.Point;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Action;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.LoadableComponent;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.xml.sax.SAXException;

import com.csf.constants.Global;
import com.csf.reporter.Log;
import com.csf.utils.CommonUtils;

public abstract class BaseSeleniumPage extends LoadableComponent<BaseSeleniumPage> {

	// Enum defining Click type for the mouse operations
	public enum ClickType {
		LEFT, RIGHT, DOUBLE
	};

	private static String pageXMLParentFolder = "PageXMLs\\Selenium\\";
	private static String commonPageXMLFileName = pageXMLParentFolder + "CommonPage.xml";

	protected Map<String, CSFElementData> pageElementDetails;
	protected Map<String, String> pageData;

	public WebDriver driver;
	public JavascriptExecutor jExecutor;

	public BaseSeleniumPage(WebDriver driver) throws ParserConfigurationException, SAXException, IOException {
		this.driver = driver;
		jExecutor = (JavascriptExecutor) driver;

		pageElementDetails = new HashMap<String, CSFElementData>();
		pageData = new HashMap<String, String>();

		loadPageDetailsFromXML();
	}

	private void loadPageDetailsFromXML() throws ParserConfigurationException, SAXException, IOException {

		SAXParserFactory factory = SAXParserFactory.newInstance();
		SAXParser saxParser = factory.newSAXParser();
		SeleniumPageXMLHandlerSAX handler = new SeleniumPageXMLHandlerSAX();

		String commonPageXMLPath = CommonUtils.getCanonicalPath(commonPageXMLFileName);
		Log.debug("Common Page XML File Path : " + commonPageXMLPath);

		saxParser.parse(commonPageXMLPath, handler);

		Map<String, CSFElementData> commonPageElementDetails = handler.getPageElementDetails();
		Log.debug("Number of common page elements : " + commonPageElementDetails.size());

		Map<String, String> commonPageData = handler.getPageData();
		Log.debug("Number of common page data : " + commonPageData.size());

		// Load Page locators
		String className = this.getClass().getSimpleName();
		String pageSpecificXMLFileName = pageXMLParentFolder + className + ".xml";
		String pageSpecificXMLPath = CommonUtils.getCanonicalPath(pageSpecificXMLFileName);
		Log.debug("Page Specific XML File Path : " + pageSpecificXMLPath);

		handler = new SeleniumPageXMLHandlerSAX();
		saxParser.parse(pageSpecificXMLPath, handler);

		Map<String, CSFElementData> pageSpecificElementDetails = handler.getPageElementDetails();
		Log.debug("Number of page specific elements : " + pageSpecificElementDetails.size());

		Map<String, String> pageSpecificData = handler.getPageData();
		Log.debug("Number of page specific data : " + pageSpecificData.size());

		pageElementDetails.putAll(commonPageElementDetails);
		pageElementDetails.putAll(pageSpecificElementDetails);
		Log.debug("Final Number of page elements : " + pageElementDetails.size());

		pageData.putAll(commonPageData);
		pageData.putAll(pageSpecificData);
		Log.debug("Final Number of page data : " + pageData.size());
	}

	public WebDriver getDriver() {
		return driver;
	}

	public String getPageData(String keyName) throws Exception {
		if (pageData.containsKey(keyName)) {
			return pageData.get(keyName);
		} else {
			throw new Exception("Key not found in Page Data. Please check key against Page XML. Key : " + keyName);
		}
	}

	public By getElementBy(String keyName) throws Exception {
		if (pageElementDetails.containsKey(keyName)) {

			CSFElementData element = pageElementDetails.get(keyName);
			String findBy = element.getFindBy();
			String findByValue = element.getFindByValue();
			By by;
			switch (findBy) {
			case "id":
				by = By.id(findByValue);
				break;
			case "name":
				by = By.name(findByValue);
				break;
			case "link text":
				by = By.linkText(findByValue);
				break;
			case "partial link text":
				by = By.partialLinkText(findByValue);
				break;
			case "tag name":
				by = By.tagName(findByValue);
				break;
			case "class name":
				by = By.className(findByValue);
				break;
			case "css":
				by = By.cssSelector(findByValue);
				break;
			case "xpath":
				by = By.xpath(findByValue);
				break;
			default:
				throw new Exception("Find By attribut is incorrect for Element name : " + keyName);
			}
			return by;
		} else {
			throw new Exception("Key not found in Page Elements. Please check key against Page XML. Key : " + keyName);
		}
	}

	public WebElement getPageElement(String keyName) throws Exception {
		return driver.findElement(getElementBy(keyName));
	}

	/** User Actions **/

	public boolean acceptAlert() {
		try {
			Alert alertBox = driver.switchTo().alert();
			alertBox.accept();
			Log.debug("The alert is accepted");
			return true;
		} catch (NoAlertPresentException e) {
			Log.error("Unable to access the alert: ", e.fillInStackTrace());
			throw new NoAlertPresentException("Alert not present");
		}
	}

	public String acceptAlertAndGetText() {
		String alertMessage = null;
		try {
			Alert alertBox = driver.switchTo().alert();
			alertMessage = alertBox.getText();
			Log.debug("Alert message : " + alertMessage);
			alertBox.accept();
			Log.debug("The alert is accepted");
		} catch (NoAlertPresentException e) {
			Log.error("Alert not present", e);
			throw new NoAlertPresentException("Alert not present", e);
		}

		return alertMessage;
	}

	public String getAlertMessage() {
		String alertMessage = null;
		try {
			Alert alertBox = driver.switchTo().alert();
			alertMessage = alertBox.getText();
			Log.debug("Alert message : " + alertMessage);
		} catch (NoAlertPresentException e) {
			Log.error("Unable to access the alert:", e);
			throw new NoAlertPresentException("Alert not present");
		}
		return alertMessage;
	}

	public void dismissAlert() {
		try {
			Alert alertBox = driver.switchTo().alert();
			alertBox.dismiss();
			Log.debug("The alert is dismissed");
		} catch (NoAlertPresentException e) {
			Log.error("Unable to access the alert: ", e.fillInStackTrace());
			throw new NoAlertPresentException("Alert not present");
		}
	}

	public boolean click(WebElement element) {
		return click(element, ClickType.LEFT, true);
	}

	public boolean click(WebElement element, ClickType cType, boolean isValidateBeforeClick) {

		if (isValidateBeforeClick) {
			waitForElement(element, Global.timeOutInSec, true);
			if (element.isDisplayed()) {
				if (element.isEnabled()) {
					if (!isReadOnly(element)) {
						if (!isVisibleInViewport(element)) {
							scrollIntoView(element);
						}
					} else {
						Log.error("Element is Read Only : " + element);
					}
				} else {
					Log.error("Element not Enabled : " + element);
				}
			} else {
				Log.error("Element not Displyed : " + element);
			}
			return false;
		}

		if (cType.equals(ClickType.LEFT)) {
			element.click();
			Log.debug("Left - Clicked on Element : " + element);
		} else {
			Actions actions = new Actions(driver);
			if (cType.equals(ClickType.RIGHT)) {
				actions.contextClick(element).perform();
				Log.debug("Right - Clicked on Element : " + element);
			} else {
				actions.doubleClick(element).perform();
				Log.debug("Double - Clicked on Element : " + element);
			}
		}
		return true;
	}

	public boolean clickByJS(WebElement element, boolean isValidateBeforeClick) {

		if (isValidateBeforeClick) {
			waitForElement(element, Global.timeOutInSec, true);
			if (element.isDisplayed()) {
				if (element.isEnabled()) {
					if (isReadOnly(element)) {
						Log.error("Element is Read Only : " + element);
					}
				} else {
					Log.error("Element not Enabled : " + element);
				}
			} else {
				Log.error("Element not Displyed : " + element);
			}
			return false;
		}

		jExecutor.executeScript("arguments[0].click();", element);
		Log.debug("Left - Clicked on Element : " + element);
		return true;
	}

	public void dragAndDropElement(WebElement initialElement, WebElement finalElement) {

		Actions builder = new Actions(driver);
		Action dragAndDrop = builder.clickAndHold(initialElement).moveToElement(finalElement).release(finalElement)
				.build();
		dragAndDrop.perform();
		Log.debug("The element is draged from" + initialElement + " to" + finalElement);
	}

	public void dropFileToElement(String filePath, WebElement target, int offsetX, int offsetY) {

		File file = new File(filePath);
		String javaScript = "var target = arguments[0]," + "    offsetX = arguments[1]," + "    offsetY = arguments[2],"
				+ "    document = target.ownerDocument || document," + "    window = document.defaultView || window;"
				+ "" + "var input = document.createElement('INPUT');" + "input.type = 'file';"
				+ "input.style.display = 'none';" + "input.onchange = function () {"
				+ "  var rect = target.getBoundingClientRect(),"
				+ "      x = rect.left + (offsetX || (rect.width >> 1)),"
				+ "      y = rect.top + (offsetY || (rect.height >> 1)),"
				+ "      dataTransfer = { files: this.files };" + ""
				+ "  ['dragenter', 'dragover', 'drop'].forEach(function (name) {"
				+ "    var evt = document.createEvent('MouseEvent');"
				+ "    evt.initMouseEvent(name, !0, !0, window, 0, 0, 0, x, y, !1, !1, !1, !1, 0, null);"
				+ "    evt.dataTransfer = dataTransfer;" + "    target.dispatchEvent(evt);" + "  });" + ""
				+ "  setTimeout(function () { document.body.removeChild(input); }, 25);" + "};"
				+ "document.body.appendChild(input);return input;";

		WebElement input = (WebElement) jExecutor.executeScript(javaScript, target, offsetX, offsetY);
		input.sendKeys(file.getAbsolutePath());

		waitUntil(Global.timeOutInSec, ExpectedConditions.stalenessOf(input));
	}

	public boolean moveToElement(WebElement element, int xOffset, int yOffset) {

		Actions builder = new Actions(driver);
		Point point = element.getLocation();

		int x = point.getX();
		int y = point.getY();

		Log.debug("Current X,Y : " + x + "," + y);

		x = x + xOffset;
		y = y + yOffset;

		Log.debug("New X,Y : " + x + "," + y);

		builder.moveToElement(element, xOffset, yOffset).build().perform();

		Log.debug("Moved OffSet to element : " + element);

		return true;
	}

	/**
	 * This function is to pass a text into an input field within UI
	 * 
	 * @param element
	 * @param strValue
	 * @param isCompare
	 * @return
	 * @throws Exception @
	 */
	public boolean setText(WebElement element, String strValue) throws Exception {

		if (null == strValue || strValue.isEmpty()) {
			Log.error("Trying to set NULL or Emplty value in field " + element);
			throw new Exception("Trying to set NULL or Emplty value in field " + element);
		}

		waitForElement(element, Global.timeOutInSec, false);
		if (element.isDisplayed()) {
			if (element.isEnabled()) {
				if (!isReadOnly(element)) {

					element.clear();
					waitForSeconds(1);
					Log.debug("Element value cleared : " + element + ", current value : " + element.getText());

					element.sendKeys(strValue);
					Log.debug("Send keys to Element : " + element + ", value : " + strValue);

					return true;
				} else {
					Log.error("Element is Read Only : " + element);
				}
			} else {
				Log.error("Element not Enabled : " + element);
			}
		} else {
			Log.error("Element not Displyed : " + element);
		}
		return false;
	}

	/**
	 * This function is to select a dropdown option using its index
	 * 
	 * @param element
	 * @param index,  -1 to select last option @
	 */
	public void selectDropDownByIndex(WebElement element, int index) {

		waitForElement(element, Global.timeOutInSec, false);

		Select dropDown = new Select(element);

		if (index == -1) {
			int optionSize = dropDown.getOptions().size();
			index = optionSize - 1;
		}

		dropDown.selectByIndex(index);
		Log.debug("The dropdown option with index " + index + " is selected");
	}

	/**
	 * This function is to select the dropdown options that displays text matching
	 * the argument
	 * 
	 * @param locator  - By object to locate the dropdown which is to be selected
	 * @param strValue - visible text to match against the dropdown option to be
	 *                 selected @
	 */
	public boolean selectDropDownByVisibleText(WebElement element, String strValue, boolean isCompareResult) {

		waitForElement(element, Global.timeOutInSec, false);

		Select dropdown = new Select(element);
		dropdown.selectByVisibleText(strValue);
		waitForSeconds(1);
		String text = null;
		if (isCompareResult) {
			text = getTextFromDropDown(element);
			if (null == text || !text.equals(strValue)) {
				Log.error("Selected value not matched. Element : " + element + ", Found : " + text + ", Expected : "
						+ strValue);
				return false;
			}
			Log.debug(
					"Selected value matched. Element : " + element + ", Found : " + text + ", Expected : " + strValue);
		}
		Log.debug("The dropdown option with text " + strValue + " is selected");
		return true;
	}

	/**
	 * This function is to select the dropdown options that value text matching the
	 * argument
	 * 
	 * @param locator  - By object to locate the dropdown which is to be selected
	 * @param strValue - visible text to match against the dropdown option to be
	 *                 selected @
	 */
	public boolean selectDropDownByValueText(WebElement element, String strValue, boolean isCompareResult) {

		waitForElement(element, Global.timeOutInSec, false);

		Select dropdown = new Select(element);
		dropdown.selectByValue(strValue);
		waitForSeconds(1);
		String text = null;
		if (isCompareResult) {
			text = getTextFromDropDown(element);
			if (null == text || !text.equals(strValue)) {
				Log.error("Selected value not matched. Element : " + element + ", Found : " + text + ", Expected : "
						+ strValue);
				return false;
			}
			Log.debug(
					"Selected value matched. Element : " + element + ", Found : " + text + ", Expected : " + strValue);
		}
		Log.debug("The dropdown option with text " + strValue + " is selected");
		return true;
	}

	/**
	 * This funtion is to maximize the Current Browser Window
	 * 
	 */
	public void maximizeWindow() {
		driver.manage().window().maximize();
		Log.debug("Window is maximized");
	}

	/**
	 * This function is to get the current window handle
	 * 
	 * @return windowHandle - returns the handle of current browser window
	 */
	public String getWindowHandle() {
		String windowHandle = driver.getWindowHandle();
		windowHandle = driver.getWindowHandle();
		Log.debug("The current window handle " + windowHandle + " is returned");
		return windowHandle;
	}

	/**
	 * This function is to switch the driver from Current Window to newly opened
	 * Window
	 */
	public void switchToLatestWindow() {
		try {
			for (String windowHandle : driver.getWindowHandles()) {
				driver.switchTo().window(windowHandle);
			}
			Log.debug("The window is switched");
		} catch (NoSuchWindowException e) {
			Log.error("Unable to switch the window: ", e.fillInStackTrace());
			throw new NoSuchWindowException("Unable to switch the window");
		}
	}

	/**
	 * This function is to switch into a frame using frame index
	 * 
	 * @param index - index of the frame to which driver has to be switched into
	 */
	public void switchToFrameByIndex(int index) {
		driver.switchTo().frame(index);
		Log.debug("The driver is switched into frame");
	}

	/**
	 * This function is to switch into a frame using the frame name
	 * 
	 * @param frameName - name of the frame to which driver has to be switched into
	 */
	public void switchToFrameByName(String frameName) {
		if (!frameName.equalsIgnoreCase(null)) {
			driver.switchTo().frame(frameName);
			Log.debug("The driver is switched to frame: " + frameName);
		} else {
			Log.debug("Unable to switch into frame as framename is null");
		}
	}

	/**
	 * This function is to switch into a frame; frame is located as a webelemet
	 * 
	 * @param locator - By object of the webelemet using which frame can be located
	 */
	public void switchToFrameByWebElement(WebElement element) {
		driver.switchTo().frame(element);
		Log.debug("The driver is switched to frame with " + element);
	}

	/**
	 * This function is to check whether there is any alert present.
	 * 
	 * 
	 * @return boolean - returns true if alert is present, else it will return false
	 */
	public boolean isAlertPresent() {
		try {
			driver.switchTo().alert();
			Log.debug("An alert box is present");
			return true;
		} catch (NoAlertPresentException e) {
			Log.debug("There is no alert present");
			return false;
		}
	}

	/**
	 * This function is to get a cookie with a specific name
	 * 
	 * @param cookieName - Name of the cookie which is to be returned
	 * @return Cookie - Returns the cookie value for the name specified, or null if
	 *         no cookie found with the given name
	 */
	public Cookie getCookie(String cookieName) {
		Cookie ck = driver.manage().getCookieNamed(cookieName);
		Log.debug("The cookie:" + cookieName + " is obtained : " + ck.toString());
		return ck;
	}

	/**
	 * This function is to delete a cookie from the browser's "cookie jar" The
	 * domain of the cookie will be ignored.
	 * 
	 * @param cookieName - name of the cookie which is to be deleted.
	 */
	public void deleteCookieNamed(String cookieName) {
		if (!cookieName.equalsIgnoreCase(null)) {
			try {
				Log.debug("The cookie:" + cookieName + " is deleted");
				driver.manage().deleteCookieNamed(cookieName);
			} catch (InvalidCookieDomainException e) {
				Log.error("Unable to delete the cookie: " + cookieName, e);
				throw new InvalidCookieDomainException("The cookie with name " + cookieName + " cannot be deleted", e);
			}
		} else
			Log.debug("Cookie Name is null; Unable to delete");
	}

	public void deleteAllCookie() {
		try {
			driver.manage().deleteAllCookies();
			Log.debug("All cookies are deleted");
		} catch (InvalidCookieDomainException e) {
			Log.error("Unable to delete all cookies", e);
			throw new InvalidCookieDomainException("Unable to delete all cookies", e);
		}
	}

	/**
	 * Implementation of fluent wait with Expected conditions
	 * 
	 * @param driver
	 * @param timeOutInSeconds
	 * @param expCondition
	 * @return
	 */
	public <T> T waitUntil(long timeOutInSeconds, ExpectedCondition<T> expCondition) {

		T returnElement = null;

		try {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
			Wait<WebDriver> wait = waitFluent(timeOutInSeconds);
			returnElement = wait.until(new Function<WebDriver, T>() {

				@Override
				public T apply(WebDriver driver) {

					try {

						return expCondition.apply(driver);

					} catch (NotFoundException | StaleElementReferenceException | InvalidElementStateException e) {

						// Log.warn("Error while waiting for expected condition : " + e.getMessage(),
						// e);
						return null;
					}
				}
			});
		} finally {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(Global.timeOutInSec));
		}

		return returnElement;
	}

	public Wait<WebDriver> waitFluent(long waiting) {

		Wait<WebDriver> wait = new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(waiting))
				.pollingEvery(Duration.ofMillis(500)).ignoring(TimeoutException.class);

		return wait;
	}

	/**
	 * Waiting for Document ready state to be as Completed.
	 */
	public void waitForPageLoad() {
		Duration timeout = Duration.ofSeconds(Global.timeOutInSec);
		WebDriverWait wait = new WebDriverWait(driver, timeout);
		wait.until(new ExpectedCondition<Boolean>() {
			public Boolean apply(WebDriver driver) {
				return jExecutor.executeScript("return document.readyState").equals("complete");
			}
		});
		waitForSeconds(1);
	}

	public void waitForElement(WebElement element, int timeOutInSec, boolean checkClickable) {

		if (null == waitUntil(timeOutInSec, ExpectedConditions.visibilityOf(element))) {
			throw new NoSuchElementException("Element is not displayed : " + element);
		}

		if (checkClickable && null == waitUntil(timeOutInSec, ExpectedConditions.elementToBeClickable(element))) {
			throw new NoSuchElementException("Element is not clickable : " + element);
		}
	}

	public boolean isReadOnly(WebElement element) {
		boolean blResult = false;
		try {
			if (element != null) {
				if (null != element.getAttribute("readonly")
						&& (element.getAttribute("readonly").equalsIgnoreCase("readonly")
								|| element.getAttribute("readonly").equalsIgnoreCase("true"))) {
					blResult = true;
				} else if (null != element.getAttribute("disabled")
						&& element.getAttribute("disabled").equalsIgnoreCase("true")) {
					blResult = true;
				} else {
					blResult = false;
					Log.debug("Element is not readonly : " + element);
				}
			} else {
				blResult = false;
				Log.error("Element is NULL");
			}
		} catch (Exception e) {
			Log.error("WebElement not found : " + element);
			throw new NoSuchElementException("WebElement not found : " + element);
		}
		return blResult;
	}

	/**
	 * This Method is used to get text of element.
	 * 
	 * @param element
	 * @return String
	 * @ @throws TextBoxElementException
	 */
	public String getText(WebElement element) {

		waitForElement(element, 5, false);

		String returnText = null;
		if (element.isDisplayed()) {
			if (isElementEnabled(element)) {
				waitForSeconds(1);
				if (null != element.getText() && !element.getText().isEmpty()) {
					returnText = element.getText();
				} else if (null != element.getAttribute("value") && !element.getAttribute("value").isEmpty()) {
					returnText = element.getAttribute("value");
				}

				Log.debug("\"" + element.toString() + "\"" + "Text Field : Available data \"" + returnText + "\"");
			} else {
				Log.error("\"" + element.toString() + "\"" + " textField is not enabled");
			}
		} else {
			Log.error("\"" + element.toString() + "\"" + " textField not displayed");
		}

		if (null != returnText) {
			Log.debug("Element : " + element.toString() + ", Text : " + returnText);
		}

		return returnText;
	}

	/**
	 * This Method is used to get text of element even if field is not enabled.
	 * 
	 * @param element
	 * @return String
	 * @ @throws TextBoxElementException
	 */
	public String getTextFromDisabledField(WebElement element) {

		waitForElement(element, 5, false);

		String returnText = null;
		if (element.isDisplayed()) {
			waitForSeconds(1);
			if (null != element.getText() && !element.getText().isEmpty()) {
				returnText = element.getText();
			} else if (null != element.getAttribute("value") && !element.getAttribute("value").isEmpty()) {
				returnText = element.getAttribute("value");
			}

			Log.debug("\"" + element.toString() + "\"" + "Text Field : Available data \"" + returnText + "\"");

		} else {
			Log.error("\"" + element.toString() + "\"" + " textField not displayed");
		}

		if (null != returnText) {
			Log.debug("Element : " + element.toString() + ", Text : " + returnText);
		}

		return returnText;
	}

	/**
	 * Get selected option from Drop Down
	 * 
	 * @param element
	 * @return text of web element @
	 */
	public String getTextFromDropDown(WebElement element) {

		waitForElement(element, Global.timeOutInSec, false);

		Select dropdown = new Select(element);
		WebElement option = dropdown.getFirstSelectedOption();

		String text = null;

		text = option.getText();
		if (null != text && !text.isEmpty())
			text = text.trim();

		return text;
	}

	/**
	 * Get number of options present in DropDown
	 * 
	 * @param element
	 * @return text of web element @
	 */
	public int getNoOfOptionsInDropDown(WebElement element) {

		waitForElement(element, Global.timeOutInSec, false);

		Select dropdown = new Select(element);
		return dropdown.getOptions().size();
	}

	/**
	 * 
	 * @param element
	 * @param key
	 * @return @
	 */
	public boolean sendKeysToElement(WebElement element, Keys key) {
		waitForElement(element, Global.timeOutInSec, true);
		element.sendKeys(key);

		return true;
	}

	/**
	 * 
	 * @param stringToType
	 */
	public void sendKeysToPage(String stringToType) {
		Actions action = new Actions(driver);
		action.sendKeys(stringToType).perform();
	}

	/**
	 * 
	 * @param stringToType
	 */
	public void sendKeysToPage(Keys keys) {
		Actions action = new Actions(driver);
		action.sendKeys(keys).perform();
	}

	/**
	 * Check if passed element is displayed or not
	 * 
	 * @param element
	 * @return true/false @
	 */
	public boolean isElementDisplayed(WebElement element) {

		if (element.isDisplayed()) {
			if (element.getAttribute("hidden") == null)
				return true;
			else
				return false;
		}
		return false;
	}

	/**
	 * Check if passed element is enabled or not
	 * 
	 * @param element
	 * @return @
	 */
	public boolean isElementEnabled(WebElement element) {

		if (element.isEnabled()) {

			String isReadonly = element.getAttribute("readonly");
			if (null != isReadonly && isReadonly.equalsIgnoreCase("true")) {
				Log.debug("Element is readonly : " + element);
				return false;
			}

			String isDisabled = element.getAttribute("disabled");
			if (null != isDisabled && isDisabled.equalsIgnoreCase("true")) {
				Log.debug("Element is disabled : " + element);
				return false;
			}

			String elementClass = element.getAttribute("class");
			if (null != elementClass && elementClass.contains("disabled")) {
				Log.debug("Element is disabled : " + element);
				return false;
			}

			Log.debug("Element enabled : " + element);
			return true;
		}

		Log.debug("Element not enabled : " + element);
		return false;
	}

	/**
	 * Iterate over the input web element list and returns the first visible element
	 * 
	 * @param elementList
	 * @return visible element
	 */
	public WebElement getVisibleFirstElement(List<WebElement> elementList) {

		for (WebElement element : elementList) {
			if (isElementDisplayed(element) && isElementExists(element, 1))
				return element;
		}

		Log.error("No visible element foud for : " + elementList);
		return null;
	}

	/**
	 * Iterate over the input web element list and returns the last visible element
	 * 
	 * @param elementList
	 * @return visible element
	 */
	public WebElement getVisibleLastElement(List<WebElement> elementList) {

		for (int i = elementList.size() - 1; i > 0; i--) {
			WebElement element = elementList.get(i);
			if (element.isDisplayed())
				return element;
		}

		return null;
	}

	public boolean scrollIntoView(WebElement element) {

		// Scroll the element into view
		jExecutor.executeScript("arguments[0].scrollIntoView()", element);

		return true;
	}

	/**
	 * 
	 * @param OElement
	 * @return @
	 */
	public boolean scrollIntoViewVerticalMiddle(WebElement element) {

		String scrollElementIntoMiddle = "var viewPortHeight = Math.max(document.documentElement.clientHeight, window.innerHeight || 0);"
				+ "var elementTop = arguments[0].getBoundingClientRect().top;"
				+ "window.scrollBy(0, elementTop-(viewPortHeight/2));";

		jExecutor.executeScript(scrollElementIntoMiddle, element);

		return true;
	}

	public void scrollToBottomOfPage() {
		jExecutor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
	}

	public void scrollToTopOfPage() {
		jExecutor.executeScript("window.scrollTo(0, 0)");
	}

	/**
	 * waitForElement This function will wait for an element to appear and then
	 * disappear
	 * 
	 * @param element        : WebElement for which we have to
	 * @param timeOutSeconds : Wait timeout
	 * @return true if found false otherwise
	 */
	public boolean waitForElementAppearAndDisapear(WebElement element, int timeOutInSeconds) {

		try {

			waitUntil(timeOutInSeconds, ExpectedConditions.visibilityOf(element));
			waitUntil(timeOutInSeconds, ExpectedConditions.elementToBeClickable(element));

			try {
				for (int i = 0; i < timeOutInSeconds; i++) {

					if (!element.isDisplayed() || element.getAttribute("style").contains("display:none"))
						return true;

					waitForSeconds(1);
				}
			} catch (NoSuchElementException e) {
				// Ignoring as element already disappeared
				return true;
			}
		} catch (Exception e) {

			Log.warn(e.getMessage(), e);
		}

		return false;
	}

	public boolean isVisibleInViewport(WebElement element) {
		return (boolean) jExecutor.executeScript("var elem = arguments[0],box = elem.getBoundingClientRect(),"
				+ "  cx = box.left + box.width / 2,cy = box.top + box.height / 2,"
				+ "  e = document.elementFromPoint(cx, cy);for (; e; e = e.parentElement) {"
				+ "  if (e === elem)return true;" + "}return false;", element);
	}

	/**
	 * This function will mouse over on the web elements using Action class of
	 * Selenium.
	 * 
	 * @param element
	 * @return @
	 */
	public boolean mouseHover(WebElement element) {

		if (!isVisibleInViewport(element)) {
			Log.debug("Element not in view port. Scrolling before mouseover. Element : " + element.toString());
			scrollIntoView(element);
		}

		Actions action = new Actions(driver);
		action.moveToElement(element).build().perform();
		Log.debug("Mouse hover action using Action class on element : " + element.toString());
		return true;
	}

	/**
	 * This function will mouse over on the web elements using JS executor
	 * 
	 * @param element
	 * @return
	 */
	public boolean mouseHoverJScript(WebElement element) {

		String mouseOverScript = "var mouseEvent = document.createEvent('MouseEvents');mouseEvent.initEvent('mouseover', true, true); arguments[0].dispatchEvent(mouseEvent);";
		jExecutor.executeScript(mouseOverScript, element);
		Log.debug("Mouse hover action using JS on element : " + element.toString());
		return true;
	}

	/**
	 * Check if passed web element is present in page or not
	 * 
	 * @param element
	 * @param TimeOutSeconds
	 * @param CheckClickable
	 * @return true if element exists in page, false otherwise
	 */
	public boolean isElementExists(WebElement element, int timeOutInSeconds) {

		try {
			WebElement elementToCheck = waitUntil(timeOutInSeconds, ExpectedConditions.visibilityOf(element));
			if (null == elementToCheck) {
				Log.debug("Element not present");
				return false;
			}
		} catch (Exception e) {
			Log.debug("Element not present");
			return false;
		}

		Log.debug("Element is present");
		return true;
	}

	/**
	 * Check if passed web element is clickable in page or not
	 * 
	 * @param element
	 * @param TimeOutSeconds
	 * @param CheckClickable
	 * @return true if element exists in page, false otherwise
	 */
	public boolean isElementClickable(WebElement element, int timeOutInSeconds) {

		if (!isElementExists(element, timeOutInSeconds)) {
			Log.debug("Element not present : " + element);
			return false;
		}

		try {
			WebElement elementToCheck = waitUntil(timeOutInSeconds, ExpectedConditions.elementToBeClickable(element));
			if (null == elementToCheck) {
				Log.debug("Element not clickable : " + element);
				return false;
			}
		} catch (Exception e) {
			Log.debug("Element not clickable : " + element);
			return false;
		}

		Log.debug("Element is clickable : " + element);
		return true;
	}

	/**
	 * MouserHover on element and verify the tooltip
	 * 
	 * @param ele
	 * @param text
	 * @return
	 */
	public boolean verifyToolTipMouseHover(WebElement element, String text) {
		scrollIntoView(element);
		if (!mouseHover(element)) {
			Log.error("Not able to mousehover on element:-" + element);
			return false;
		}
		String strText = text.replaceAll("(\\r|\\n|\\r\\n)+", " ");
		String elementText = element.getAttribute("data-tooltip");
		String strElementText = elementText.replaceAll("(\\r|\\n|\\r\\n)+", " ");

		if (!strElementText.contains(strText)) {
			Log.error("Tool tip for " + element + " incorrect during moushover");
			return false;
		}
		return true;
	}

	/**
	 * Click on element and verify the tooltip
	 * 
	 * @param ele
	 * @param text
	 * @return @
	 */
	public boolean verifyToolTipClick(WebElement element, String text) {

		if (!click(element, ClickType.LEFT, true)) {
			Log.error("Not able to click on element:-" + element);
			return false;
		}
		String strText = text.replaceAll("(\\r|\\n|\\r\\n)+", " ");
		String elementText = element.getAttribute("data-tooltip");
		String strElementText = elementText.replaceAll("(\\r|\\n|\\r\\n)+", " ");

		if (!strElementText.contains(strText)) {
			Log.error("Tool tip for " + element + " incorrect on click");
			return false;
		}
		return true;
	}

	/**
	 * 
	 * @param inputElement
	 * @param textToEnter
	 * @param textToCheck              - NULL to select first value
	 * @param isOnlyClick
	 * @param optionElementsList
	 * @param isExactMatchToBeSelected
	 * @return
	 * @throws Exception @
	 */
	public boolean setTextDynamic(WebElement inputElement, String textToEnter, String textToCheck, boolean isOnlyClick,
			List<WebElement> optionElementsList, boolean isExactMatchToBeSelected) throws Exception {

		waitForElement(inputElement, 5, true);
		int selectCounter = -1;

		if (isElementDisplayed(inputElement)) {
			scrollIntoViewVerticalMiddle(inputElement);
			waitForSeconds(1);
		}

		mouseHoverJScript(inputElement);

		if (isOnlyClick || textToEnter == null) {
			for (int i = 0; i < 5; i++) {

				try {
					click(inputElement, ClickType.LEFT, true);
				} catch (Exception e) {
					clickByJS(inputElement, true);
				}
				waitForSeconds(5);
				if (optionElementsList.size() > 0) {
					break;
				}

				sendKeysToElement(inputElement, Keys.RETURN);
				waitForSeconds(5);
				if (optionElementsList.size() > 0) {
					break;
				}
			}
		}

		if (!isOnlyClick && textToEnter != null) {
			if (!setText(inputElement, textToEnter)) {
				throw new Exception(
						"Not able to enter text '" + textToEnter + "' in dynamic input element : " + inputElement);
			}
			Log.debug("Set text in dynamic input box : " + textToEnter);
			waitForSeconds(5);
		}

		if (null != textToCheck && textToCheck.contains("#")) {
			selectCounter = Integer.parseInt(textToCheck.split("#")[1]);
			Log.debug("Selecting option index : " + selectCounter);
		}

		for (int i = 0; i < 10; i++) {
			Log.debug("Waiting for 3 seconds before checking dynamic drop down list again!");
			waitForSeconds(3);
			if (optionElementsList.size() > 0) {
				break;
			}
		}

		if (optionElementsList.size() <= 0) {
			throw new Exception(
					"No options displayed. Not able to click in dynamic input/select element : " + inputElement);
		}

		int visibleOptionCounter = -1;
		for (int i = 0; i < optionElementsList.size(); i++) {
			WebElement element = optionElementsList.get(i);
			if (isElementDisplayed(element) && isElementClickable(element, 2)) {
				visibleOptionCounter++;
				boolean isClick = false;
				if (selectCounter == -1) {
					String elementText = getText(element);
					if (null == elementText)
						elementText = "";
					if (null == textToCheck) {
						Log.debug("Clicking first option in list!");
						isClick = true;
					} else {

						Log.debug("Current option : " + elementText);
						if (isExactMatchToBeSelected) {
							if (elementText.equalsIgnoreCase(textToCheck)) {
								Log.debug("Clicking exact matching option in list!");
								isClick = true;
							}
						} else {
							if (elementText.toLowerCase().contains(textToCheck.toLowerCase())) {
								Log.debug("Clicking partial matching option in list!");
								isClick = true;
							}
						}
					}
				} else {
					if (selectCounter == visibleOptionCounter) {
						Log.debug("Selecting option at index : " + (i + 1));
						isClick = true;
					}
				}

				if (isClick) {

					if (clickByJS(element, true)) {
						waitForSeconds(2);
						if (!isOnlyClick) {
							if (isElementExists(inputElement, 2) && isElementDisplayed(inputElement)
									&& isElementClickable(inputElement, 2)) {
								sendKeysToElement(inputElement, Keys.TAB);
								waitForSeconds(2);
							}
						}
						return true;
					} else {
						throw new Exception(
								"Not able to click option '" + textToCheck + "' in dynamic option element list");
					}
				}
			}
		}

		throw new Exception("Not able to select '" + textToCheck + "' from dynamic option list : " + inputElement);
	}

	public void deleteAttributeFromElement(WebElement element, String attribute) throws AWTException {

		// Execute Javascript to delete attribute from the element
		String javaScript = "arguments[0].removeAttribute('" + attribute + "')";
		jExecutor.executeScript(javaScript, element);
	}

	/**
	 * 
	 * @param fileElement
	 * @param filePath
	 * @throws AWTException
	 */
	public void uploadFile(WebElement fileInputElement, String filePath) throws AWTException {

		// Execute Javascript to reveal the element
		jExecutor.executeScript("arguments[0].style.display = 'block';", fileInputElement);

		// Send keys to file input
		fileInputElement.sendKeys(filePath);
	}

	/**
	 * Stop execution for specified seconds
	 * 
	 * @param seconds
	 * @throws InterruptedException
	 * @throws Exception
	 */
	public void waitForSeconds(long seconds) {

		try {
			Log.debug("Explicit static wait for : " + seconds + " Seconds");
			long waitTime = seconds * 1000;
			Thread.sleep(waitTime);
		} catch (InterruptedException e) {
			Log.error("Error in static wait for : " + seconds + " Seconds", e);
		}
	}
}