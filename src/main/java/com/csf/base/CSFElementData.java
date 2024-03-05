package com.csf.base;

public class CSFElementData {

	private String elementName;
	private String findBy;
	private String findByValue;

	public CSFElementData(String elementName, String findBy, String findByValue) {
		this.elementName = elementName;
		this.findBy = findBy;
		this.findByValue = findByValue;
	}

	public String getElementName() {
		return elementName;
	}

	public void setElementName(String elementName) {
		this.elementName = elementName;
	}

	public String getFindBy() {
		return findBy;
	}

	public void setFindBy(String findBy) {
		this.findBy = findBy;
	}

	public String getFindByValue() {
		return findByValue;
	}

	public void setFindByValue(String findByValue) {
		this.findByValue = findByValue;
	}

	@Override
	public String toString() {

		return "Element Name : " + elementName + "\n\tFind By : " + findBy + "\n\tFind By Value : " + findByValue;
	}
}
