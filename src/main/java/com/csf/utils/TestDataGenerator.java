package com.csf.utils;

import java.util.Locale;

import com.devskiller.jfairy.Fairy;
import com.devskiller.jfairy.producer.BaseProducer;
import com.devskiller.jfairy.producer.DateProducer;
import com.devskiller.jfairy.producer.net.NetworkProducer;
import com.devskiller.jfairy.producer.person.Address;
import com.devskiller.jfairy.producer.person.Person;
import com.devskiller.jfairy.producer.text.TextProducer;

public class TestDataGenerator {

	Fairy fairy = null;

	Person person = null;
	Address address = null;
	DateProducer dateProducer = null;
	BaseProducer baseProducer = null;
	NetworkProducer networkProducer = null;
	TextProducer textProducer = null;

	Locale loc = null;;
	String cDate = null;

	public TestDataGenerator() {

		fairy = Fairy.create();
		person = fairy.person();
		address = person.getAddress();
		dateProducer = fairy.dateProducer();
		baseProducer = fairy.baseProducer();
		networkProducer = fairy.networkProducer();
		textProducer = fairy.textProducer();

		cDate = CommonUtils.getDate(0, "yyyyMMddhhmmss");
	}

	public TestDataGenerator(Locale loc) {
		this.loc = loc;
		fairy = Fairy.create(loc);
		person = fairy.person();
		address = person.getAddress();
		dateProducer = fairy.dateProducer();
		baseProducer = fairy.baseProducer();
		networkProducer = fairy.networkProducer();
		textProducer = fairy.textProducer();

		cDate = CommonUtils.getDate(0, "yyyyMMddhhmmss");
	}

	public String getAddressCountry() {
		return loc.getCountry();
	}

	public String getAddressCity() {
		return address.getCity();
	}

	public String getAddressLine1() {
		return address.getAddressLine1();
	}

	public String getAddressLine2() {
		return address.getAddressLine2();
	}

	public String getAddressZip() {
		return address.getPostalCode();
	}

	public String getTelephoneNumber() {
		return "987-654-3210";
	}

	public String getMobileNumber() {
		return "9876543210";
	}

	public String getLastName() {
		return person.getLastName();
	}

	public String getLastNameUnique() {
		return cDate;
	}

	public String getLastNameUniqueAlpha() throws Exception {
		return getLastName() + CommonUtils.getRandomString(10);
	}

	public String getFullName() {
		return person.getFullName();
	}

	public String getFirstName() {
		return person.getFirstName();
	}

	public String getMiddleName() {
		String middleName = person.getMiddleName();
		if (null == middleName || middleName.isEmpty())
			middleName = "M";
		return middleName;
	}

	public String getParagraph(int sentenceCount) {
		return textProducer.paragraph(sentenceCount);
	}

	public String getSentance(int wordCount) {
		return textProducer.sentence(wordCount);
	}

	public String getWord(int count) {
		return textProducer.word(count);
	}

	public String getPassword() {
		return person.getPassword();
	}

	public String getEmail() {

		String email = person.getEmail();
		String[] emailParts = email.split("@");
		email = emailParts[0] + cDate + "@" + emailParts[1];
		return email;
	}
}