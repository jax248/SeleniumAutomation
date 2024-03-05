package com.csf.base;

import java.util.HashMap;
import java.util.Map;

import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class SeleniumPageXMLHandlerSAX extends DefaultHandler {
	private StringBuilder currentValue = new StringBuilder();

	private Map<String, CSFElementData> pageElementDetails;
	private Map<String, String> pageData;

	@Override
	public void startDocument() {
		pageElementDetails = new HashMap<String, CSFElementData>();
		pageData = new HashMap<String, String>();
	}

	@Override
	public void endDocument() {
		// Nothing to do
	}

	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) {

		// reset the tag value
		currentValue.setLength(0);

		if (qName.equalsIgnoreCase("element")) {
			String name = attributes.getValue("name");
			String findby = attributes.getValue("findby");
			String findbyvalue = attributes.getValue("findbyvalue");

			CSFElementData element = new CSFElementData(name, findby, findbyvalue);
			pageElementDetails.put(name, element);
		} else if (qName.equalsIgnoreCase("data")) {
			String name = attributes.getValue("name");
			String value = attributes.getValue("value");

			pageData.put(name, value);
		}
	}

	@Override
	public void endElement(String uri, String localName, String qName) {

		// Nothing to do
	}

	// http://www.saxproject.org/apidoc/org/xml/sax/ContentHandler.html#characters%28char%5B%5D,%20int,%20int%29
	// SAX parsers may return all contiguous character data in a single chunk,
	// or they may split it into several chunks
	@Override
	public void characters(char ch[], int start, int length) {

		// The characters() method can be called multiple times for a single text node.
		// Some values may missing if assign to a new string

		// avoid doing this
		// value = new String(ch, start, length);

		// better append it, works for single or multiple calls
		currentValue.append(ch, start, length);

	}

	public Map<String, CSFElementData> getPageElementDetails() {
		return pageElementDetails;
	}

	public Map<String, String> getPageData() {
		return pageData;
	}
}
