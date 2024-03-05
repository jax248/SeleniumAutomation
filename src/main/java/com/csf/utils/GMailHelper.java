package com.csf.utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import com.csf.reporter.Log;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.NoSuchProviderException;
import jakarta.mail.Part;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.SearchTerm;

public class GMailHelper {

	private static String imapHost = "imap.gmail.com";
	private static String imapPort = "993";

	private static String smtpHost = "smtp.gmail.com";

	private static String smtpSSLPort = "465";
	// private static String smtpTLSPort = "587";

	private String userName = null;
	private String password = null;

	public static void main(String[] args) throws InterruptedException, IOException, MessagingException {

		String userName = "adeccoTest.Automation@gmail.com";
		String password = "Testing@0987";

		GMailHelper gmailHelper = new GMailHelper(userName, password);

		// String mailTo = "Arpit.Gupta@AdeccoGroup.com";
		// String mailCC = "ankur.nishad@adeccona.com,sandeep.srivastava@adeccona.com";
		// String subjectLine = "Test Subject";
		// String subjectBody = "Test Body";
		// String filePath =
		// "C:\\Users\\nishad_a\\Downloads\\ScreenShots_Verify_Candidate
		// details_5_2_20188_28_18AM.Doc";

		// gmailHelper.sendMail(mailTo, mailCC, subjectLine, subjectBody, null);

		/*
		 * Mail search code
		 */
		String keyword = "Forgot Password";
		@SuppressWarnings("deprecation")
		Date mailSendTime = new Date("Tue Nov 19 04:00:00 EDT 2019");
		Log.info("Mail send time : " + mailSendTime.toString());

		// List<Message> inboxMessageList = gmailHelper.searchEmail(0, "INBOX", keyword,
		// null);
		List<Message> inboxMessageList = gmailHelper.searchFirstNthEmail(0, "INBOX", keyword, null, 10);

		Message firstMessage = inboxMessageList.get(0);
		String body = gmailHelper.getText(true, firstMessage);

		System.out.println("Message Subject : " + firstMessage.getSubject());
		System.out.println("Message Content : " + body);

	}

	/**
	 * Constructor
	 * 
	 * @param userName
	 * @param password
	 */
	public GMailHelper(String userName, String password) {

		this.userName = userName;
		this.password = password;
	}

	/**
	 * Set IMAP session
	 */
	public Session setIMAPSession() {

		// IMAP settings
		Properties properties = new Properties();

		// server setting
		properties.put("mail.imap.host", imapHost);
		properties.put("mail.imap.port", imapPort);

		// SSL setting
		properties.setProperty("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
		properties.setProperty("mail.imap.socketFactory.fallback", "false");
		properties.setProperty("mail.imap.socketFactory.port", String.valueOf(imapPort));

		return Session.getInstance(properties);
	}

	/**
	 * Set SMTP SSL session
	 */
	public Session setSMTPSSLSession() {

		Properties properties = new Properties();

		// mail username and password
		properties.setProperty("mail.user", userName);
		properties.setProperty("mail.password", password);

		/*
		 * SMTP SSL settings
		 */
		// Setup mail server
		properties.setProperty("mail.smtp.host", smtpHost);
		properties.put("mail.smtp.port", smtpSSLPort);
		properties.put("mail.smtp.auth", "true");
		properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");

		// session = Session.getDefaultInstance(properties);

		return Session.getInstance(properties, new jakarta.mail.Authenticator() {
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(userName, password);
			}
		});
	}

	/**
	 * Send mail to required user
	 * 
	 * @param mailTo,     Comma separated for multiple (e.g.
	 *                    abc@test.com,efg@test.com)
	 * @param mailCC,     Comma separated for multiple (e.g.
	 *                    abc@test.com,efg@test.com)
	 * @param subjectLine
	 * @param messageBody
	 * @param filePath
	 * @throws AddressException
	 * @throws MessagingException
	 */
	public void sendMail(String mailTo, String mailCC, String subjectLine, String messageBody, String filePath)
			throws AddressException, MessagingException {

		Session session = setSMTPSSLSession();

		MimeMessage message = new MimeMessage(session);
		message.setFrom(new InternetAddress(userName));
		message.addRecipients(Message.RecipientType.TO, InternetAddress.parse(mailTo));
		if (null != mailCC)
			message.addRecipients(Message.RecipientType.CC, InternetAddress.parse(mailCC));
		message.setSubject(subjectLine);

		if (null != filePath) {
			// Create the message part
			BodyPart messageBodyPart = new MimeBodyPart();

			// Now set the actual message
			messageBodyPart.setText(messageBody);

			// Create a multipar message
			Multipart multipart = new MimeMultipart();

			// Set text message part
			multipart.addBodyPart(messageBodyPart);

			// Part two is attachment
			messageBodyPart = new MimeBodyPart();
			DataSource source = new FileDataSource(filePath);
			messageBodyPart.setDataHandler(new DataHandler(source));
			messageBodyPart.setFileName(filePath);
			multipart.addBodyPart(messageBodyPart);

			// Send the complete message parts
			message.setContent(multipart);
		} else {
			message.setText(messageBody);
		}

		// send the message
		Transport.send(message);

		Log.info("Mail sent!");
	}

	/**
	 * Searches for e-mail messages containing the specified keyword in Subject
	 * field. This method search in first specific number of mails only.
	 * 
	 * @param no         of seconds to wait before checking for mails
	 * @param folderName (e.g. INBOX)
	 * @param keyword    Search with this Keyword in subject line
	 * @param Date       object after which emails to be searched. Null for any date
	 * @param noOfMails  first n number of mails to search in
	 * @throws InterruptedException
	 */
	public List<Message> searchFirstNthEmail(int noOfSecToWait, String folderName, final String keyword, Date aDate,
			int noOfMails) throws InterruptedException {

		Session session = setIMAPSession();

		List<Message> returnList = new ArrayList<>();

		try {

			Thread.sleep(noOfSecToWait * 1000);

			Log.info("Connects to Message Store");
			Store store = session.getStore("imap");
			store.connect(userName, password);

			Log.info("Opens folder : " + folderName);
			Folder folderInbox = store.getFolder(folderName);
			folderInbox.open(Folder.READ_ONLY);

			int noOfMessages = folderInbox.getMessageCount();
			Log.info("Total no of mails : " + noOfMessages);
			Message[] messagesArray = folderInbox.getMessages(noOfMessages - noOfMails, noOfMessages);

			Log.info("Found first " + noOfMails + " mails in Folder : " + folderName
					+ ". Searching message with Subject line : " + keyword);

			List<Message> foundMessages = new ArrayList<>();

			for (Message message : messagesArray) {

				if (message.getSubject().contains(keyword)
						&& (null == aDate || message.getReceivedDate().after(aDate))) {
					foundMessages.add(message);
				}
			}

			Log.info("Number of messages found : " + foundMessages.size());
			for (int i = 0; i < foundMessages.size(); i++) {

				Message message = foundMessages.get(i);

				Log.debug("Current message received date : " + message.getReceivedDate());
				/* assuming you retrieved 'message' from your folder object */
				Message copyOfMessage = new MimeMessage((MimeMessage) message);
				returnList.add(copyOfMessage);
			}

			Log.info("Disconnecting...");
			folderInbox.close(false);
			store.close();

		} catch (NoSuchProviderException ex) {
			Log.error("No provider found.\n" + ex.getMessage());
			ex.printStackTrace();
		} catch (MessagingException ex) {
			Log.error("Could not connect to the message store.\n" + ex.getMessage());
			ex.printStackTrace();
		}

		return returnList;
	}

	/**
	 * Use searchFirstNthEmail method instead. THis method takes much time to
	 * search. <br/>
	 * Searches for e-mail messages containing the specified keyword in Subject
	 * field.
	 * 
	 * @param no         of seconds to wait before checking for mails
	 * @param folderName (e.g. INBOX)
	 * @param keyword    Search with this Keyword in subject line
	 * @param Date       object after which emails to be searched. Null for any date
	 * @throws InterruptedException
	 */
	@Deprecated
	public List<Message> searchEmail(int noOfSecToWait, String folderName, final String keyword, Date aDate)
			throws InterruptedException {

		Session session = setIMAPSession();

		List<Message> returnList = new ArrayList<>();

		try {

			Thread.sleep(noOfSecToWait * 1000);

			Log.info("Connects to Message Store");
			Store store = session.getStore("imap");
			store.connect(userName, password);

			Log.info("Opens folder : " + folderName);
			Folder folderInbox = store.getFolder(folderName);
			folderInbox.open(Folder.READ_ONLY);

			Log.info("Creates search condition for Folder : " + folderName + ". Searching message with Subject line : "
					+ keyword);
			SearchTerm searchCondition = new SearchTerm() {

				private static final long serialVersionUID = 1L;

				@Override
				public boolean match(Message message) {
					try {
						if (message.getSubject().contains(keyword)
								&& (null == aDate || message.getReceivedDate().after(aDate))) {
							return true;
						}
					} catch (MessagingException ex) {
						Log.error(ex.getMessage());
						ex.printStackTrace();
					}
					return false;
				}
			};

			Log.info("Performs search through the folder : " + folderName);
			Message[] foundMessages = folderInbox.search(searchCondition);

			Log.info("Number of messages found : " + foundMessages.length);
			for (int i = 0; i < foundMessages.length; i++) {

				Message message = foundMessages[i];

				/* assuming you retrieved 'message' from your folder object */
				Message copyOfMessage = new MimeMessage((MimeMessage) message);

				returnList.add(copyOfMessage);
			}

			Log.info("Disconnecting...");
			folderInbox.close(false);
			store.close();

		} catch (NoSuchProviderException ex) {
			Log.error("No provider found.\n" + ex.getMessage());
			ex.printStackTrace();
		} catch (MessagingException ex) {
			Log.error("Could not connect to the message store.\n" + ex.getMessage());
			ex.printStackTrace();
		}

		return returnList;
	}

	/**
	 * Return the primary text content of the message part.
	 */
	public String getText(boolean textIsHtml, Part p) throws MessagingException, IOException {

		if (p.isMimeType("text/*")) {
			String s = (String) p.getContent();
			textIsHtml = p.isMimeType("text/html");
			return s;
		}

		if (p.isMimeType("multipart/alternative")) {

			Log.info("refer html text over plain text");
			// prefer html text over plain text
			Multipart mp = (Multipart) p.getContent();
			String text = null;
			for (int i = 0; i < mp.getCount(); i++) {
				Part bp = mp.getBodyPart(i);
				if (bp.isMimeType("text/plain")) {
					if (text == null)
						text = getText(textIsHtml, bp);
					continue;
				} else if (bp.isMimeType("text/html")) {
					String s = getText(textIsHtml, bp);
					if (s != null)
						return s;
				} else {
					return getText(textIsHtml, bp);
				}
			}
			return text;
		} else if (p.isMimeType("multipart/*")) {
			Multipart mp = (Multipart) p.getContent();
			for (int i = 0; i < mp.getCount(); i++) {
				String s = getText(textIsHtml, mp.getBodyPart(i));
				if (s != null)
					return s;
			}
		}

		return null;
	}
}
