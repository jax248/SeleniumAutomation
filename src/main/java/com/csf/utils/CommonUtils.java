package com.csf.utils;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;

import com.csf.reporter.Log;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class CommonUtils {

	public static String GetTodaysDateString() {
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");
		LocalDate localDate = LocalDate.now();
		return dtf.format(localDate).toString();
	}

	public static int getNoOfFilesInDir(String dirPath, String fileExt) {
		File dir = new File(dirPath);
		int count = 0;
		for (File file : dir.listFiles()) {
			if (file.isFile() && file.getName().endsWith(fileExt)) {
				count++;
			}
		}
		Log.debug("Number of files for ext '" + fileExt + "': " + count);
		return count;
	}

	public static int getNoOfFilesInDir(String dirPath, String fileNameContains, String fileExt) {
		File dir = new File(dirPath);
		int count = 0;
		for (File file : dir.listFiles()) {
			if (file.isFile() && file.getName().endsWith(fileExt) && file.getName().contains(fileNameContains)) {
				count++;
			}
		}
		Log.debug("Number of files for ext '" + fileExt + "' and file name contains '" + fileNameContains + "': "
				+ count);
		return count;
	}

	public static List<String> getFilesPathInDir(String dirPath, String fileNameContains, String fileExt)
			throws IOException {
		File dir = new File(dirPath);
		List<String> returnList = new ArrayList<>();
		for (File file : dir.listFiles()) {
			if (file.isFile()) {
				String fileName = file.getName();

				if (null == fileNameContains && null == fileExt) {
					returnList.add(file.getCanonicalPath());
					continue;
				}

				if (null != fileNameContains && fileName.contains(fileNameContains) && null != fileExt
						&& fileName.endsWith(fileExt)) {
					returnList.add(file.getCanonicalPath());
					continue;
				}

				if (null != fileExt && fileName.endsWith(fileExt)) {
					returnList.add(file.getCanonicalPath());
					continue;
				}

				if (null != fileNameContains && fileName.contains(fileNameContains)) {
					returnList.add(file.getCanonicalPath());
					continue;
				}

			} else if (file.isDirectory()) {
				List<String> tempList = getFilesPathInDir(file.getCanonicalPath(), fileNameContains, fileExt);
				returnList.addAll(tempList);
			}
		}
		Log.debug("Number of files for ext '" + fileExt + "' and file name contains '" + fileNameContains + "': "
				+ returnList.size());
		return returnList;
	}

	public static int getNoOfSubDirsInDir(String dirPath, String subDirNameContains) {
		File dir = new File(dirPath);
		int count = 0;
		for (File file : dir.listFiles()) {
			if (file.isDirectory() && file.getName().contains(subDirNameContains)) {
				count++;
			}
		}
		Log.debug("Number of Sub Dirs for name contains '" + subDirNameContains + "': " + count);
		return count;
	}

	public static boolean CreateJUnitFile(HashMap<String, String> TestCaseDetails, HashMap<String, String> ErrorDetails,
			String SuiteName, String FilePath) throws FileNotFoundException {
		String JUnitFile = "";

		int FailedCount = 0;

		JUnitFile = "<testsuites>" + "\n";

		for (Entry<String, String> entry : TestCaseDetails.entrySet()) {
			String value = entry.getValue();

			if (value.equals("FAILED"))
				FailedCount++;
		}

		JUnitFile = JUnitFile + "	<testsuite Name = \"" + SuiteName + "\" test = \"" + TestCaseDetails.size()
				+ "\" failures = \"" + FailedCount + "\" time = \"" + "0" + "\">" + "\n";

		for (Entry<String, String> entry : TestCaseDetails.entrySet()) {

			String Key = entry.getKey();
			String value = entry.getValue();

			if (value.equals("FAILED")) {
				JUnitFile = JUnitFile + "			<testcase name = \"" + Key + "\" classname = \"" + SuiteName
						+ "\" time = \"" + "0" + "\" status = \"fail\">" + "\n";
				if (ErrorDetails.get(Key) == null)
					JUnitFile = JUnitFile + "				<error message = \"" + "Error Details Not Found" + "\"/>"
							+ "\n";
				else
					JUnitFile = JUnitFile + "				<error message = \"" + ErrorDetails.get(Key) + "\"/>"
							+ "\n";

				JUnitFile = JUnitFile + "			</testcase>" + "\n";
			} else {
				JUnitFile = JUnitFile + "			<testcase name = \"" + Key + "\" classname = \"" + SuiteName
						+ "\" time = \"" + "0" + "\" status = \"pass\"/>" + "\n";
			}

		}

		JUnitFile = JUnitFile + "	</testsuite>" + "\n" + "</testsuites>";

		try (PrintStream out = new PrintStream(new FileOutputStream(FilePath))) {
			out.print(JUnitFile);
		}

		return true;
	}

	public static boolean sendMail(boolean debug, String subject, String text, String attachmentPath,
			String attachmentName) {

		// Object Instantiation of a properties file.
		Properties props = new Properties();

		props.put("mail.smtp.auth", "false");
		props.put("mail.smtp.user", "kushwah_s@am.adecco.net");

		props.put("mail.smtp.host", "mailhost2.am.adecco.net");

		try {

			Session session = Session.getDefaultInstance(props, null);

			session.setDebug(debug);

			MimeMessage msg = new MimeMessage(session);

			msg.setText(text);

			msg.setSubject(subject);

			if (!"".equals(attachmentPath)) {

				Multipart multipart = new MimeMultipart();
				MimeBodyPart messageBodyPart = new MimeBodyPart();
				DataSource source = new FileDataSource(attachmentPath);
				messageBodyPart.setDataHandler(new DataHandler(source));
				messageBodyPart.setFileName(attachmentName);
				multipart.addBodyPart(messageBodyPart);
				msg.setContent(multipart);
			}

			msg.setFrom(new InternetAddress("kushwah_s"));

			msg.addRecipient(Message.RecipientType.TO, new InternetAddress("AutomationTestResults@adecco.com"));

			/*
			 * for(int i=0;i<to.length;i++){ msg.addRecipient(Message.RecipientType.TO, new
			 * InternetAddress(to[i])); }
			 */
			// for(int i=0;i<cc.length;i++){
			// msg.addRecipient(Message.RecipientType.CC, new
			// InternetAddress(cc[i]));
			// }
			//
			// for(int i=0;i<bcc.length;i++){
			// msg.addRecipient(Message.RecipientType.BCC, new
			// InternetAddress(bcc[i]));
			// }

			msg.saveChanges();

			Transport transport = session.getTransport("smtp");

			transport.connect();

			transport.sendMessage(msg, msg.getAllRecipients());

			transport.close();

			return true;

		} catch (Exception mex) {
			mex.printStackTrace();
			return false;
		}
	}

	/**
	 * Fetch first value matching with regex in the input and return
	 * 
	 * @param regEx
	 * @param input
	 * @return First matching string
	 */
	public static String getValueByRegExMatching(String regEx, String input) {

		Pattern pattern = Pattern.compile(regEx);
		Matcher matcher = pattern.matcher(input);
		while (matcher.find()) {

			return matcher.group(0);
		}

		return null;
	}

	/**
	 * Get desired date in passed format.
	 * 
	 * @param days   (0 for current, +ve for future and -ve for past dates)
	 * @param format (pass null for default : 'MM/dd/yyyy')
	 * @return date in passed format
	 */
	public static String getDate(int days, String format) {

		if (null == format)
			format = "MM/dd/yyyy";

		SimpleDateFormat dateFormat = new SimpleDateFormat(format);
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, days);

		return dateFormat.format(cal.getTime());
	}

	/**
	 * Get desired date(future or past) based on user date input.
	 * 
	 * @param days   - (0 for current, +ve for future and -ve for past dates)
	 * @param format - (pass null for default : 'MM/dd/yyyy')
	 * @param date   - Reference date
	 * @return date in passed format
	 * @throws ParseException
	 */
	public static String getDate(int days, String format, String date) throws ParseException {

		if (null == format)
			format = "MM/dd/yyyy";

		SimpleDateFormat sdf = new SimpleDateFormat(format);
		Date d = sdf.parse(date);
		Calendar cal = Calendar.getInstance();
		cal.setTime(d);
		cal.add(Calendar.DATE, days);
		return sdf.format(cal.getTime());
	}

	/**
	 * Verify vertical orders of passed element. Assuming first parameter element
	 * above of second parameter element.
	 * 
	 * @param upperElement
	 * @param lowerElement
	 * @return true/false
	 */
	public static boolean verifyElementVerticalOrder(WebElement upperElement, WebElement lowerElement) {

		Point upperPoint = upperElement.getLocation();
		Point lowerPoint = lowerElement.getLocation();

		if (upperPoint.getY() < lowerPoint.getY())
			return true;
		else
			return false;
	}

	/**
	 * Fetch Canonical path of file under resources folder
	 * 
	 * @param pathUnderResourcesDir
	 * @return absolute path
	 * @throws IOException
	 */
	public static String getCanonicalPath(String pathUnderResourcesDir) throws IOException {

		String filePath = System.getProperty("user.dir") + "\\resources\\" + pathUnderResourcesDir;

		File file = new File(filePath);
		Log.debug("File Path Check 1 : " + filePath);
		if (file.exists()) {
			return file.getCanonicalPath();
		} else {

			filePath = System.getProperty("user.dir") + "\\target\\resources\\" + pathUnderResourcesDir;
			file = new File(filePath);
			Log.debug("File Path Check 2 : " + filePath);
			if (file.exists()) {
				return file.getCanonicalPath();
			} else {

				filePath = System.getProperty("user.dir") + "\\src\\test\\resources\\" + pathUnderResourcesDir;
				file = new File(filePath);
				Log.debug("File Path Check 3 : " + filePath);
				if (file.exists()) {
					return file.getCanonicalPath();
				} else {
					Log.error("File not found in resource directory : " + pathUnderResourcesDir);
					throw new IOException("File not found in resource directory : " + pathUnderResourcesDir);
				}
			}
		}
	}

	/**
	 * Verify passed values are present in text to verify from
	 * 
	 * @param textToVerifyFrom
	 * @param contentToVerify
	 * @return null if success, or error message
	 * @throws Exception
	 */
	public static String verifyStringContains(String textToVerifyFrom, String... contentToVerify) throws Exception {

		String errorMsg = "";

		textToVerifyFrom = textToVerifyFrom.replace("\n", " ").replace("\r", " ");

		for (String text : contentToVerify) {

			if (!textToVerifyFrom.contains(text))
				errorMsg += "Not Found : " + text + "\n";
		}

		if (errorMsg.trim().isEmpty())
			errorMsg = null;
		else {
			Log.error("Text to verify from : " + textToVerifyFrom);
			errorMsg = "Following values are not present in Text to verify from : \n" + errorMsg;
		}

		return errorMsg;
	}

	/**
	 * Write down Map's key value pair to a properties file
	 * 
	 * @param map
	 * @param filePath
	 * @return true, if success, false otherwise
	 * @throws IOException
	 * @throws FileNotFoundException
	 */
	public synchronized static void writePropertiesToFile(Map<String, String> map, String propFilePath,
			String fieldDescription) throws FileNotFoundException, IOException {

		Properties properties = new Properties();
		Set<String> set = map.keySet();
		Iterator<String> itr = set.iterator();

		while (itr.hasNext()) {
			String key = (String) itr.next();
			String value = map.get(key);
			properties.setProperty(key, value);
		}

		RandomAccessFile rFile = null;
		FileChannel fileChannel = null;
		FileLock lock = null;
		try {

			File file = null;
			URI uri = null;
			if (propFilePath.contains("file:")) {
				uri = URI.create(propFilePath);
				file = new File(uri);
			} else {
				file = new File(propFilePath);
				uri = file.toURI();
			}

			Log.debug("Properties file path : " + uri.getPath());

			rFile = new RandomAccessFile(file, "rw");
			fileChannel = rFile.getChannel();
			lock = fileChannel.lock();

			properties.store(Channels.newOutputStream(fileChannel), fieldDescription);
		} catch (Exception e) {

			e.printStackTrace();
			Log.error(e.getMessage());
		} finally {
			if (null != lock)
				lock.release();
			if (null != fileChannel)
				fileChannel.close();
			if (null != rFile)
				rFile.close();
		}
	}

	/**
	 * Write down Map's key value pair to a text file. Values will be stored as:
	 * key=value
	 * 
	 * @param map
	 * @param filePath
	 * @return true, if success, false otherwise
	 * @throws IOException
	 * @throws FileNotFoundException
	 */
	public synchronized static void writeMapToTextFile(Map<String, String> map, String filePath)
			throws FileNotFoundException, IOException {

		String fileString = "#File Created on : " + getDate(0, "HH:mm:ss dd MMM, yyyy");
		Set<String> set = map.keySet();
		Iterator<String> itr = set.iterator();

		while (itr.hasNext()) {
			String key = (String) itr.next();
			String value = map.get(key);
			fileString += System.lineSeparator() + key + "=" + value;
		}

		RandomAccessFile rFile = null;
		FileChannel fileChannel = null;
		FileLock lock = null;
		try {

			File file = null;
			URI uri = null;
			if (filePath.contains("file:")) {
				uri = URI.create(filePath);
				file = new File(uri);
			} else {
				file = new File(filePath);
				uri = file.toURI();
			}

			Log.debug("Write Text file path : " + uri.getPath());
			file.getParentFile().mkdirs();

			rFile = new RandomAccessFile(file, "rw");
			fileChannel = rFile.getChannel();
			lock = fileChannel.lock();

			byte[] inputBytes = fileString.getBytes();
			ByteBuffer buffer = ByteBuffer.wrap(inputBytes);

			fileChannel.write(buffer);

		} catch (Exception e) {

			e.printStackTrace();
			Log.error(e.getMessage());
		} finally {
			if (null != lock)
				lock.release();
			if (null != fileChannel)
				fileChannel.close();
			if (null != rFile)
				rFile.close();
		}
	}

	public synchronized static void writeStringToTextFile(String text, String filePath)
			throws FileNotFoundException, IOException {
		String[] split = text.split("<NL>");
		String n = "";
		for (int i = 0; i < split.length; i++) {

			n += split[i] + System.lineSeparator();
		}

		RandomAccessFile rFile = null;
		FileChannel fileChannel = null;
		FileLock lock = null;
		try {

			File file = null;
			URI uri = null;
			if (filePath.contains("file:")) {
				uri = URI.create(filePath);
				file = new File(uri);
			} else {
				file = new File(filePath);
				uri = file.toURI();
			}

			Log.debug("Write Text file path : " + uri.getPath());
			file.getParentFile().mkdirs();

			rFile = new RandomAccessFile(file, "rw");
			fileChannel = rFile.getChannel();
			lock = fileChannel.lock();

			byte[] inputBytes = n.getBytes();
			ByteBuffer buffer = ByteBuffer.wrap(inputBytes);

			fileChannel.write(buffer);

		} catch (Exception e) {

			e.printStackTrace();
			Log.error(e.getMessage());
		} finally {
			if (null != lock)
				lock.release();
			if (null != fileChannel)
				fileChannel.close();
			if (null != rFile)
				rFile.close();
		}
	}

	/**
	 * Write down Map's key value pair to a properties file
	 * 
	 * @param propFilePath (network drive path)
	 * @param key
	 * @param value
	 * @param maxRows      (0 to ignore)
	 * @return
	 * @throws FileNotFoundException
	 * @throws IOException
	 */
	public synchronized static boolean writePropertiesToFile(String propFilePath, String key, String value, int maxRows)
			throws FileNotFoundException, IOException {

		File file = null;
		URI uri = null;
		if (propFilePath.contains("file:")) {
			uri = URI.create(propFilePath);
			file = new File(uri);
		} else {
			file = new File(propFilePath);
			uri = file.toURI();
		}

		Log.debug("Properties file path : " + uri.getPath());

		FileLock lock = null;
		RandomAccessFile rFile = null;
		FileChannel fileChannel = null;

		boolean returnValue = false;

		Properties properties = new Properties();

		if (!file.exists()) {

			Log.debug("Creating File : " + uri.getPath());
			file.createNewFile();
			properties.put(key, value);
			properties.store(new FileOutputStream(file), null);
			returnValue = true;
		} else {

			try {

				rFile = new RandomAccessFile(file, "rw");
				fileChannel = rFile.getChannel();
				lock = fileChannel.lock();
				properties.load(Channels.newInputStream(fileChannel));
				rFile.setLength(0);
				int rowCount = properties.size();
				if (maxRows != 0 && rowCount >= maxRows) {
					Log.debug("Clearing properties file content...");
					properties.clear();
				}
				properties.put(key, value);
				properties.store(Channels.newOutputStream(fileChannel), null);
				returnValue = true;
			} catch (Exception e) {

				e.printStackTrace();
				Log.error(e.getMessage());
			} finally {
				if (null != lock)
					lock.release();
				if (null != fileChannel)
					fileChannel.close();
				if (null != rFile)
					rFile.close();
			}
		}

		return returnValue;
	}

	/**
	 * Read data from properties file and return properties object
	 * 
	 * @param propFilePath
	 * @return properties
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	public static Properties getDetailsFromPropertiesFile(String propFilePath)
			throws FileNotFoundException, IOException, URISyntaxException {

		URI uri = URI.create(propFilePath);
		Log.debug("Properties file path : " + uri.getPath());
		File file = new File(uri);
		FileLock lock = null;
		RandomAccessFile rFile = null;
		FileChannel fileChannel = null;

		Properties properties = new Properties();

		if (file.exists()) {

			try {

				rFile = new RandomAccessFile(file, "rw");
				fileChannel = rFile.getChannel();
				lock = fileChannel.lock();
				properties.load(Channels.newInputStream(fileChannel));
			} catch (Exception e) {

				e.printStackTrace();
				Log.error(e.getMessage());
			} finally {
				if (null != lock)
					lock.release();
				if (null != fileChannel)
					fileChannel.close();
				if (null != rFile)
					rFile.close();
			}
		}
		return properties;
	}

	/**
	 * Read data from txt file in below format and return hashmap
	 * 
	 * key=value
	 * 
	 * @param filePath
	 * @return
	 * @throws Exception
	 */
	public static Map<String, String> readTextFile(String filePath) throws Exception {

		Map<String, String> customerData = new HashMap<>();
		RandomAccessFile rFile = null;
		try {

			File file = null;
			URI uri = null;
			if (filePath.contains("file:")) {
				uri = URI.create(filePath);
				file = new File(uri);
			} else {
				file = new File(filePath);
				uri = file.toURI();
			}

			Log.debug("Read File path : " + uri.getPath());

			rFile = new RandomAccessFile(file, "r");

			String line;
			while ((line = rFile.readLine()) != null) {
				if (line.contains("=")) {
					String[] splitLines = line.split("=");
					String columnKey = splitLines[0];
					String columnValue = "";
					if (splitLines.length > 1)
						columnValue = splitLines[1];
					// Log.debug("Adding value in Map : [" + columnKey + " : " +
					// columnValue + "]");
					customerData.put(columnKey, columnValue);
				}
			}
		} catch (Exception e) {
			Log.error(e.getMessage(), e);
		} finally {
			if (null != rFile)
				rFile.close();
		}

		return customerData;
	}

	/**
	 * Read data from txt file in below format and return hashmap
	 * 
	 * key=value
	 * 
	 * @param filePath
	 * @return
	 * @throws Exception
	 */
	public static boolean isFileExists(String filePath) throws Exception {

		try {

			File file = null;
			URI uri = null;
			if (filePath.contains("file:")) {
				uri = URI.create(filePath);
				file = new File(uri);
			} else {
				file = new File(filePath);
				uri = file.toURI();
			}

			Log.debug("File path to check : " + uri.getPath());
			if (file.exists() & file.isFile()) {
				return true;
			}
		} catch (Exception e) {
			Log.error(e.getMessage(), e);
		}

		return false;
	}

	/**
	 * This will append String link to the passed file name
	 * 
	 * @param line
	 * @param fileName
	 * @return true if success, false otherwise
	 * @throws IOException
	 */
	public static boolean writeCSVFile(String line, String fileName) throws IOException {

		String filePath = System.getProperty("output.directory") + "\\" + fileName;
		Log.debug("CSV file path : " + filePath);

		boolean returnValue = false;

		// append to end of file
		FileWriter fw = null;
		BufferedWriter bw = null;

		try {

			fw = new FileWriter(filePath, true);
			bw = new BufferedWriter(fw);

			String content = line + "\n";

			bw.write(content);

			bw.flush();
			returnValue = true;

		} catch (IOException e) {

			e.printStackTrace();
			Log.error(e.getMessage());

		} finally {

			try {

				if (bw != null)
					bw.close();

				if (fw != null)
					fw.close();

			} catch (IOException ex) {
				ex.printStackTrace();
				Log.error(ex.getMessage());

			}
		}

		return returnValue;
	}

	public static String getCurrentExecutionStartPath() throws IOException {

		String filePath = System.getProperty("user.dir");
		File wsFolder = new File(filePath);
		if (wsFolder.exists()) {
			return wsFolder.getCanonicalPath();
		} else {
			throw new IOException("Not able to find current execution folder path : " + wsFolder);
		}
	}

	public static String getRandomSSN(String delimiter) {

		Random random = new Random();

		int iThree = 132 + random.nextInt(789);
		// Log.debug("iThree : " + iThree);
		int iTwo = 12 + random.nextInt(71);
		// Log.debug("iTwo : " + iTwo);
		int iFour = 1423 + random.nextInt(7788);
		// Log.debug("iFour : " + iFour);
		String ssnValue = iThree + delimiter + iTwo + delimiter + iFour;
		// Log.debug("Initial SSN Value : " + ssnValue);
		return ssnValue;
	}

	public static String getValidSSN(String prefix, String delimiter) {

		String generatedSSN = getRandomSSN(delimiter);
		String updatedSSNValue = null;
		if (prefix != null) {
			updatedSSNValue = prefix + generatedSSN.substring(prefix.length());
			return updatedSSNValue;
		} else {
			return generatedSSN;
		}
		// Log.debug("Updated SSN Value : " + updatedSSNValue);

	}

	/**
	 * Get parent folder path
	 * 
	 * @param filePath
	 * @return
	 * @throws IOException
	 */
	public static String getParentFolderPath(String filePath) throws IOException {

		Log.debug("Finding Parent File path for  : " + filePath);
		File folder = new File(filePath);
		folder = folder.getAbsoluteFile().getParentFile();
		String returnPath = folder.getCanonicalPath();

		if (null == returnPath)
			throw new IOException("Not able to find parent for File at Path : " + filePath);
		Log.debug("Parent File path  : " + returnPath);
		return returnPath;
	}

	/**
	 * Get grand parent folder path
	 * 
	 * @param filePath
	 * @return
	 * @throws IOException
	 */
	public static String getGrandParentFolderPath(String filePath) throws IOException {

		Log.debug("Finding Grand Parent File path for  : " + filePath);
		File folder = new File(filePath);
		folder = folder.getAbsoluteFile().getParentFile();
		folder = folder.getAbsoluteFile().getParentFile();
		String returnPath = folder.getCanonicalPath();

		if (null == returnPath)
			throw new IOException("Not able to find parent for File at Path : " + filePath);

		return returnPath;
	}

	/**
	 * Fetch URLs from passed String text
	 * 
	 * @param text
	 * @return
	 */
	public static List<String> extractUrls(String text) {
		List<String> containedUrls = new ArrayList<String>();
		String urlRegex = "((https?|ftp|gopher|telnet|file):((//)|(\\\\))+[\\w\\d:#@%/;$()~_?\\+-=\\\\\\.&]*)";
		Pattern pattern = Pattern.compile(urlRegex, Pattern.CASE_INSENSITIVE);
		Matcher urlMatcher = pattern.matcher(text);

		while (urlMatcher.find()) {
			containedUrls.add(text.substring(urlMatcher.start(0), urlMatcher.end(0)));
		}

		return containedUrls;
	}

	/**
	 * This will return random string with specified length
	 * 
	 * @param stringLength
	 * @return random string
	 * @throws Exception
	 */
	public static String getRandomString(int stringLength) throws Exception {

		if (stringLength < 1)
			throw new Exception("Passed String length value should be greater than 0");

		String randomStringBase = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
		String returnString = "";
		Random rnd = new Random();
		for (int i = 0; i < stringLength; i++) {
			char randomChar = randomStringBase.charAt(rnd.nextInt(randomStringBase.length()));
			returnString = returnString + randomChar;
		}

		return returnString;
	}

	/**
	 * This method generates random alphanumeric String
	 * 
	 * @return int
	 */
	private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

	public static String randomAlphaNumeric(int count) {
		StringBuilder builder = new StringBuilder();
		while (count-- != 0) {
			int character = (int) (Math.random() * ALPHA_NUMERIC_STRING.length());
			builder.append(ALPHA_NUMERIC_STRING.charAt(character));
		}
		return builder.toString();
	}

	/**
	 * This method gives valid SIN for Canada
	 * 
	 * @return
	 * @throws Exception
	 */

	public static String getValidSIN() throws Exception {

		int[] s = generateRandomSIN();

		while (!isSINValid(s))
			s = generateRandomSIN();

		String returnString = "";
		for (int i = 0; i < s.length; i++) {
			returnString += s[i];
		}
		return returnString;
	}

	/**
	 * This method gives valid SSN and SIN
	 * 
	 * @return
	 * @throws Exception
	 */

	public static String getValidSSN_SIN(String prefix, String delimiter) throws Exception {

		String ssnValue = getValidSSN(prefix, delimiter);

		int[] ssnArray = new int[ssnValue.length()];
		for (int i = 0; i < ssnValue.length(); i++) {
			Character charValue = ssnValue.charAt(i);
			ssnArray[i] = Integer.parseInt(charValue.toString());
		}

		while (!isSINValid(ssnArray)) {
			ssnValue = getValidSSN(prefix, delimiter);
			ssnArray = new int[ssnValue.length()];
			for (int i = 0; i < ssnValue.length(); i++) {
				Character charValue = ssnValue.charAt(i);
				ssnArray[i] = Integer.parseInt(charValue.toString());
			}
		}

		return ssnValue;
	}

	/**
	 * To generate random SIN
	 * 
	 * @return
	 */
	private static int[] generateRandomSIN() {

		Random r = new Random();
		int[] s = new int[9];

		for (int i = 0; i < 9; i++)
			s[i] = r.nextInt(10);

		return s;
	}

	/**
	 * This method will return SIN with same last 4 digits as the passed SIN
	 * 
	 * @param ssnValue
	 * @return SIN
	 * @throws Exception
	 */
	public static String getValidSINLast4Same(String ssnValue) throws Exception {

		int[] oldSSNArray = new int[ssnValue.length()];
		for (int i = 0; i < ssnValue.length(); i++) {
			Character charValue = ssnValue.charAt(i);
			oldSSNArray[i] = Integer.parseInt(charValue.toString());
		}

		for (int i = 0; i < 10; i++) {
			for (int j = 0; j < 10; j++) {

				int[] newSSNArray = Arrays.copyOf(oldSSNArray, oldSSNArray.length);
				newSSNArray[3] = i;
				newSSNArray[4] = j;

				// Log.debug("Old SSN array : " + Arrays.toString(oldSSNArray));
				// Log.debug("New SSN array : " + Arrays.toString(newSSNArray));

				if (!Arrays.equals(oldSSNArray, newSSNArray)) {
					// Log.debug("Checking SSN : " + Arrays.toString(newSSNArray));
					if (isSINValid(newSSNArray)) {
						String returnString = "";
						for (int k = 0; k < newSSNArray.length; k++) {
							returnString += newSSNArray[k];
						}
						Log.debug("SSN with same last 4 digits generated : " + returnString);
						return returnString;
					}
				}
			}
		}

		Log.warn("Not able to generate SSN with same last 4 digits as " + ssnValue);
		return null;
	}

	/**
	 * To verify if SIN is valid
	 * 
	 * @param sin
	 * @return
	 * @throws Exception
	 */
	private static boolean isSINValid(int[] sinValue) throws Exception {

		if (sinValue.length != 9)
			return false;

		// The right side of the addition, multiplies the odd index's value by 2, then
		// breaks each result into
		// individual digits, then adds them together

		int evenNumbers = 0;
		int oddNumbers = 0;

		for (int i = 0; i < sinValue.length - 1; i++) {
			if (i % 2 == 0) {
				evenNumbers = evenNumbers * 10 + sinValue[i];
			} else {
				oddNumbers = oddNumbers * 10 + sinValue[i];
			}
		}

		// Log.debug("Odd Numbers : " + oddNumbers);
		// Log.debug("Even Numbers : " + evenNumbers);

		oddNumbers = oddNumbers * 2;

		int sumOddDigits = 0;
		while (oddNumbers != 0) {

			int lastDigit = oddNumbers % 10;
			sumOddDigits += lastDigit;
			oddNumbers = oddNumbers / 10;
		}

		int sumEvenDigits = 0;
		while (evenNumbers != 0) {

			int lastDigit = evenNumbers % 10;
			sumEvenDigits += lastDigit;
			evenNumbers = evenNumbers / 10;
		}

		// Log.debug("Sum of Odd Numbers : " + sumOddDigits);
		// Log.debug("Sum of Even Numbers : " + sumEvenDigits);

		int total = sumOddDigits + sumEvenDigits;

		// Log.debug("Total : " + total);

		// The final modulous 10 operator is to handle the scenarios where the total
		// is divisble by 10, in those cases, the check sum should be 0, not 10
		int checkDigit = (10 - (total % 10)) % 10;

		return sinValue[sinValue.length - 1] == checkDigit;
	}

	/**
	 * This method used to handle file upload. Call this with absolute file path to
	 * be uploaded after clicking on "Browse" button.
	 * 
	 * @param filePath
	 * @throws AWTException
	 */
	public static void uploadFileUsingRobotAPI(String filePath) throws AWTException {

		Log.debug("Copying file path to Clip board : " + filePath);
		setClipboardData(filePath);
		// native key strokes for CTRL, V and ENTER keys
		Robot robot = new Robot();
		robot.delay(1000);

		Log.debug("Hit ctrl+v paste fiel path in browse window");
		robot.keyPress(KeyEvent.VK_CONTROL);
		robot.keyPress(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_CONTROL);
		robot.delay(1000);

		Log.debug("Hit enter to close browse");
		robot.keyPress(KeyEvent.VK_ENTER);
		robot.keyRelease(KeyEvent.VK_ENTER);
		robot.delay(1000);
	}

	/**
	 * Passed string variable will be copied to clipboard
	 * 
	 * @param string
	 */
	public static void setClipboardData(String string) {

		StringSelection stringSelection = new StringSelection(string);
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
	}

	/**
	 * Get string value from clipboard
	 * 
	 * @param string
	 * @throws IOException
	 * @throws UnsupportedFlavorException
	 */
	public static String getClipboardData() throws UnsupportedFlavorException, IOException {

		Toolkit toolkit = Toolkit.getDefaultToolkit();
		Clipboard clipboard = toolkit.getSystemClipboard();
		String result = (String) clipboard.getData(DataFlavor.stringFlavor);

		Log.debug("Clipboard String : " + result);

		return result;
	}

	/**
	 * Save current open browser widow with default settings
	 * 
	 * @throws AWTException
	 * @throws IOException
	 * @throws UnsupportedFlavorException
	 */
	public static String saveCurrentOpenedPage(String storePath, String fileName)
			throws AWTException, UnsupportedFlavorException, IOException {

		// native key strokes for CTRL, S and ENTER keys
		Robot robot = new Robot();
		robot.delay(1000);

		Log.debug("Hit ctrl+s to save current browser window");
		robot.keyPress(KeyEvent.VK_CONTROL);
		robot.keyPress(KeyEvent.VK_S);
		robot.keyRelease(KeyEvent.VK_S);
		robot.keyRelease(KeyEvent.VK_CONTROL);
		robot.delay(10000);

		if (null == fileName) {
			robot.keyPress(KeyEvent.VK_CONTROL);
			robot.keyPress(KeyEvent.VK_C);
			robot.keyRelease(KeyEvent.VK_C);
			robot.keyRelease(KeyEvent.VK_CONTROL);
			robot.delay(3000);

			fileName = getClipboardData();
		}

		String filePath = storePath + File.separator + fileName;

		setClipboardData(filePath);
		robot.delay(3000);

		Log.debug("Hit ctrl+v to paste new path in browser window");
		robot.keyPress(KeyEvent.VK_CONTROL);
		robot.keyPress(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_CONTROL);
		robot.delay(3000);

		Log.debug("Hit enter to click on Save button");
		robot.keyPress(KeyEvent.VK_ENTER);
		robot.keyRelease(KeyEvent.VK_ENTER);
		robot.delay(2000);

		return filePath;
	}

	/**
	 * Remove invalid chars from file name
	 * 
	 * @param fileName
	 * @return
	 */
	public static String removeInvalidCharsForFile(String fileName) {

		String invalidCharRemoved = fileName.replaceAll("[^a-zA-Z0-9]", "_");
		invalidCharRemoved = invalidCharRemoved.replaceAll("_+", "_");
		return invalidCharRemoved;
	}

	public static boolean isProcessRunning(String serviceName) {
		try {
			// Kill applications here
			String TASKLIST = "tasklist";
			Process p = Runtime.getRuntime().exec(TASKLIST);
			BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.toUpperCase().contains(serviceName.toUpperCase())) {
					Log.debug("Found Process : " + serviceName);
					return true;
				}
			}
		} catch (Exception ex) {
			Log.error("Error occurred while executing EnvironmentConfig.isProcessRunning : " + ex.getMessage(), ex);
		}

		return false;

	}

	public static void killProcess(String serviceName) {
		try {
			String KILL = "taskkill /F /IM ";
			Runtime.getRuntime().exec(KILL + serviceName).waitFor();
		} catch (Exception ex) {
			Log.error("Error occurred while executing EnvironmentConfig.isProcessRunning : " + ex.getMessage(), ex);
		}
	}

	/**
	 * Checking is passed string is numeric or not
	 * 
	 * @param s
	 * @return
	 */
	public static boolean isNumeric(String s) {
		return s.matches("[-+]?\\d*\\.?\\d+");
	}

	/**
	 * Check if passed String is Int or not
	 * 
	 * @param strNum
	 * @return
	 */
	public static boolean isInt(String strNum) {
		boolean ret = true;
		try {

			Integer.parseInt(strNum);

		} catch (NumberFormatException e) {
			ret = false;
		}
		return ret;
	}

	/**
	 * Checked if passed String is Double or not
	 * 
	 * @param strNum
	 * @return
	 */
	public static boolean isDouble(String strNum) {
		boolean ret = true;
		try {

			Double.parseDouble(strNum);

		} catch (NumberFormatException e) {
			ret = false;
		}
		return ret;
	}

	public static void deleteEmptyFolderSubFolders(String baseFolderPath) {
		// to end the recursive loop
		File baseFolder = new File(baseFolderPath);
		if (!baseFolder.exists()) {
			// Log.error("Can't delete. Path does not exists : " + baseFolderPath);
			return;
		}

		if (baseFolder.isFile()) {
			// Log.debug("Can't delete. It's file : " + baseFolderPath);
			return;
		} else {
			boolean onlyFiles = true;
			// Check if only file exists, then don't delete
			for (File f : baseFolder.listFiles()) {
				if (f.isDirectory()) {
					onlyFiles = false;
					break;
				}
			}

			if (baseFolder.listFiles().length > 0 && onlyFiles) {
				// Log.debug("Only files exists. Not deleting : " + baseFolderPath);
				return;
			}

			for (File f : baseFolder.listFiles()) {
				// call recursively
				deleteEmptyFolderSubFolders(f.getAbsolutePath());
			}
		}

		// Check if any file or directory present
		if (baseFolder.listFiles().length == 0) {
			if (baseFolder.delete()) {
				Log.debug("Deleted folder: " + baseFolder.getAbsolutePath());
			} else {
				Log.error("Error deleting folder: " + baseFolder.getAbsolutePath());
			}
		}
	}

	public static void createFolderStructure(String path) {

		File file = new File(path);
		if (file.exists()) {
			return;
		}

		if (file.isFile()) {
			file = file.getParentFile();
		}

		file.mkdirs();
	}

	public static String sanitizeString(String inputString) {
		inputString = inputString.replaceAll("[^a-zA-Z0-9\\.\\,\\(\\)\\[\\]\\s_-]", "");
		inputString = inputString.replaceAll("\\s+", " ");
		return inputString.trim();
	}

	public static String removeAllSpacesAndNewLines(String inputString) {
		inputString = inputString.replaceAll("\\s+", "");
		inputString = inputString.replaceAll("\\n", "");
		inputString = inputString.replaceAll("\\r", "");
		return inputString.trim();
	}

	public static String getEncodedString(String inputString) throws UnsupportedEncodingException {

		inputString = inputString.replaceAll("%", "%25");
		inputString = inputString.replaceAll("\\s+", "%20");
		return inputString;
	}

	/**
	 * Returns any input phone number in (xxx) xxx-xxxx format
	 * 
	 * @param phoneNumber
	 * @return
	 */
	public static String getPhoneFormat(String phoneNumber) {

		phoneNumber = String.format("%s-%s-%s", phoneNumber.substring(0, 3), phoneNumber.substring(3, 6),
				phoneNumber.substring(6));
		String splitted[] = phoneNumber.split("-");
		return phoneNumber = "(" + splitted[0] + ")" + " " + splitted[1] + "-" + splitted[2];

	}

	/**
	 * Returns any input phone number in (xxx) xxx-xxxx format
	 * 
	 * @param phoneNumber
	 * @return
	 */
	public static String getPhoneFormatSanitized(String phoneNumber) {

		phoneNumber = phoneNumber.replaceAll("\\(", "");
		phoneNumber = phoneNumber.replaceAll("\\)", "");
		phoneNumber = phoneNumber.replaceAll("-", "");
		phoneNumber = phoneNumber.replaceAll("\\s+", "");
		return phoneNumber;
	}

	public static List<String> compareStringLists(List<String> baseList, List<String> listToCompare) {
		List<String> notFoundList = new ArrayList<String>();

		outerLoop: for (String stringToCompare : listToCompare) {
			for (String baseString : baseList) {
				if (baseString.equals(stringToCompare))
					continue outerLoop;
			}
			notFoundList.add(stringToCompare);
		}
		return notFoundList;
	}

	public static void main(String[] args) {
		clearSystemTempDirectory();
	}

	public static void clearSystemTempDirectory() {

		String baseFolderPath = System.getProperty("java.io.tmpdir");
		Log.debug("Deleting TEMP dir at path : " + baseFolderPath);

		File baseFolder = new File(baseFolderPath);
		deleteDir(baseFolder);
	}

	public static void deleteDir(File dir) {

		String dirPath = null;
		try {
			dirPath = dir.getCanonicalPath();
		} catch (Exception e) {
			Log.warn("Not able to get canonical path : " + dir.getPath());
		}

		File[] files = dir.listFiles();
		if (files != null) {
			for (final File file : files) {

				String filePath = null;
				try {
					filePath = file.getCanonicalPath();
				} catch (Exception e) {
					Log.warn("Not able to get canonical path : " + file.getPath());
				}

				try {
					deleteDir(file);
					// Log.debug("Deleted file at path : " + filePath);
				} catch (Exception e) {
					Log.warn("Not able to delete file at path : " + filePath);
				}
			}
		}

		try {
			dir.delete();
			// Log.debug("Deleted Directory at path : " + dirPath);
		} catch (Exception e) {
			Log.warn("Not able to delete directory/content of path : " + dirPath);
		}
	}

	public static void validateResponse(ClassicHttpResponse serverResponse, int statusCode, String errorMsg)
			throws Exception {

		if (statusCode != serverResponse.getCode()) {

			int responseCode = serverResponse.getCode();
			HttpEntity responseEntity = serverResponse.getEntity();
			String responseString = "NA";
			if (null != responseEntity) {
				responseString = EntityUtils.toString(responseEntity);
			}
			throw new Exception(errorMsg + "\nResponse code as : " + responseCode + "\nResponse : " + responseString);
		}
	}
}